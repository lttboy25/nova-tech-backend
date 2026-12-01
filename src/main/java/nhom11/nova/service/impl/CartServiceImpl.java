package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;

import nhom11.nova.dto.cart.CartResponseDTO;
import nhom11.nova.entity.Cart;
import nhom11.nova.entity.CartItem;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.ProductVariant;
import nhom11.nova.entity.User;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.mapper.CartMapper;
import nhom11.nova.repository.CartRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.ProductVariantRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.CartService;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * nova
 * Author: Phi Hoàng
 * Date: 10/09/2026
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartMapper cartMapper;

    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;

    private static boolean sameVariant(CartItem item, UUID variantId) {
        UUID current = item.getVariant() == null ? null : item.getVariant().getVariantId();
        return Objects.equals(current, variantId);
    }

    @Override
    @Transactional(readOnly = true)
    public CartResponseDTO getCartByUserId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new AppException(ErrorCode.CART_NOT_FOUND));

        return cartMapper.toResponseDTO(cart);
    }

    @Override
    @Transactional
    public CartResponseDTO addProductInCart(String email, UUID productId, UUID variantId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new AppException(ErrorCode.CART_NOT_FOUND));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));


        if (product.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND, "Sản phẩm không còn được bán");
        }
        if (product.getStatus() == ProductStatus.OUT_OF_STOCK || product.getStock() <= 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK, "Sản phẩm đã hết hàng");
        }

        // Sản phẩm có biến thể -> bắt buộc chọn biến thể đang bán của chính sản phẩm này
        ProductVariant variant = null;
        if (variantId != null) {
            variant = variantRepository.findById(variantId)
                    .filter(v -> v.getProduct().getProductId().equals(productId))
                    .orElseThrow(() -> new AppException(ErrorCode.VARIANT_NOT_FOUND));
            if (!Boolean.TRUE.equals(variant.getActive())) {
                throw new AppException(ErrorCode.VARIANT_NOT_FOUND, "Phiên bản này không còn được bán");
            }
        } else if (product.hasVariants()) {
            throw new AppException(ErrorCode.VARIANT_REQUIRED);
        }
        int available = variant != null ? variant.getStock() : product.getStock();
        if (available <= 0) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK,
                    variant != null ? "Phiên bản \"" + variant.getName() + "\" đã hết hàng" : "Sản phẩm đã hết hàng");
        }

        CartItem  cartItemIsExisted = cart.getCartItems()
                .stream()
                .filter(cartItem -> cartItem.getProduct().getProductId().equals(productId) && sameVariant(cartItem, variantId))
                .findFirst()
                .orElse(null);

        if(cartItemIsExisted!=null){
            if (cartItemIsExisted.getQuantity() >= available) {
                throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
            }
            cartItemIsExisted.increaseQuantity();
        }else{
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .variant(variant)
                    .quantity(1)
                    .unitPrice(variant != null ? variant.getPrice() : product.getPrice())
                    .build();
            cart.addItem(cartItem);
        }
//        aiEvents.interaction(productId, InteractionType.ADD_TO_CART);
        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO deleteProductInCart(String email, UUID productId, UUID variantId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new AppException(ErrorCode.CART_NOT_FOUND));

        // Ưu tiên đúng biến thể; gọi kiểu cũ (không có variantId) thì xóa dòng đầu tiên của sản phẩm
        CartItem cartItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getProductId().equals(productId) && sameVariant(item, variantId))
                .findFirst()
                .or(() -> variantId != null ? java.util.Optional.<CartItem>empty() : cart.getCartItems().stream()
                        .filter(item -> item.getProduct().getProductId().equals(productId))
                        .findFirst())
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        cart.removeItem(cartItem);

        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO updateQuantityForCart(String email, UUID cartItemId, Integer quantity) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new AppException(ErrorCode.CART_NOT_FOUND));

        CartItem cartItem = cart.getCartItems().stream()
                .filter(item -> item.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() ->
                        new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        if (quantity == null) {
            throw new AppException(ErrorCode.INVALID_QUANTITY);
        }
        if (quantity < 1) {
            throw new AppException(ErrorCode.INVALID_QUANTITY);
        }

        Product currentProduct = productRepository.findById(cartItem.getProduct().getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        if (currentProduct.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND, "Sản phẩm không còn được bán");
        }
        if (cartItem.getVariant() != null && !Boolean.TRUE.equals(cartItem.getVariant().getActive())) {
            throw new AppException(ErrorCode.VARIANT_NOT_FOUND, "Phiên bản này không còn được bán");
        }
        if (quantity > cartItem.availableStock()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        cartItem.setQuantity(quantity);

        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO clearCart(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new AppException(ErrorCode.CART_NOT_FOUND));
        cart.clear();
        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }
}
