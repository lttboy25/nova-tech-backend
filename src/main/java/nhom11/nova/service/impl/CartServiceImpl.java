package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;

import nhom11.nova.dto.cart.CartResponseDTO;
import nhom11.nova.entity.Cart;
import nhom11.nova.entity.CartItem;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.User;
import nhom11.nova.enums.ProductStatus;
import nhom11.nova.mapper.CartMapper;
import nhom11.nova.repository.CartRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.CartService;
import nhom11.nova.exception.AppException;
import nhom11.nova.exception.ErrorCode;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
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
    public CartResponseDTO addProductInCart(String email, UUID productId) {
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

        CartItem  cartItemIsExisted = cart.getCartItems()
                .stream()
                .filter(cartItem -> cartItem.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if(cartItemIsExisted!=null){
            if (cartItemIsExisted.getQuantity() >= product.getStock()) {
                throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
            }
            cartItemIsExisted.increaseQuantity();
        }else{
            if (product.getStock() < 1) {
                throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
            }
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(1)
                    .unitPrice(product.getPrice())
                    .build();
            cart.addItem(cartItem);
        }
//        aiEvents.interaction(productId, InteractionType.ADD_TO_CART);
        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponseDTO deleteProductInCart(String email, UUID productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_EXISTED));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new AppException(ErrorCode.CART_NOT_FOUND));

        CartItem cartItem = cart.getCartItems().stream()
                .filter(item -> item.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if(cartItem!=null){
            cart.removeItem(cartItem);
        }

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
        if (quantity == 0) {
            throw new AppException(ErrorCode.INVALID_QUANTITY);
        }
        int newQuantity = Math.addExact(cartItem.getQuantity(), quantity);

        if (newQuantity < 1) {
            throw new AppException(ErrorCode.INVALID_QUANTITY);
        }

        Product currentProduct = productRepository.findById(cartItem.getProduct().getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));
        if (currentProduct.getStatus() == ProductStatus.INACTIVE) {
            throw new AppException(ErrorCode.PRODUCT_NOT_FOUND, "Sản phẩm không còn được bán");
        }
        if (newQuantity > currentProduct.getStock()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }

        cartItem.setQuantity(newQuantity);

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
