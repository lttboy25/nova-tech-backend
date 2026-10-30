package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.ai.event.AiEventPublisher;
import nhom11.nova.ai.event.InteractionType;
import nhom11.nova.dto.cart.CartResponseDTO;
import nhom11.nova.entity.Cart;
import nhom11.nova.entity.CartItem;
import nhom11.nova.entity.Product;
import nhom11.nova.entity.User;
import nhom11.nova.mapper.CartMapper;
import nhom11.nova.repository.CartRepository;
import nhom11.nova.repository.ProductRepository;
import nhom11.nova.repository.UserRepository;
import nhom11.nova.service.CartService;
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
    private final AiEventPublisher aiEvents;
    private final ProductRepository productRepository;

    @Override
    public CartResponseDTO getCartByUserId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+email));

        return cartMapper.toResponseDTO(cart);
    }

    @Override
    public CartResponseDTO addProductInCart(String email, UUID productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+email));
        Product product = productRepository.findById(productId)
                .orElseThrow(()->new RuntimeException("Không tìm thấy product với id: "+productId));

        CartItem  cartItemIsExisted = cart.getCartItems()
                .stream()
                .filter(cartItem -> cartItem.getProduct().getProductId().equals(productId))
                .findFirst()
                .orElse(null);

        if(cartItemIsExisted!=null){
            cartItemIsExisted.increaseQuantity();
        }else{
            CartItem cartItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(1)
                    .unitPrice(product.getPrice())
                    .build();
            cart.addItem(cartItem);
        }
        aiEvents.interaction(productId, InteractionType.ADD_TO_CART);
        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }

    @Override
    public CartResponseDTO deleteProductInCart(String email, UUID productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+email));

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
    public CartResponseDTO updateQuantityForCart(String email, UUID cartItemId, Integer quantity) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với email: "+email));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+email));

        CartItem cartItem = cart.getCartItems().stream()
                .filter(item -> item.getCartItemId().equals(cartItemId))
                .findFirst()
                .orElse(null);

        int newQuantity = cartItem.getQuantity() + quantity;

        if(newQuantity < 1){
            throw new RuntimeException("Số luợng sản phẩm phải lớn hơn 0");
        }

        if(quantity > cartItem.getProduct().getStock()){
            throw new RuntimeException("Số lượng sản phẩm vượt quá tồn kho");
        }

        cartItem.setQuantity(newQuantity);

        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }
}
