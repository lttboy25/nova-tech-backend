package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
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
    private final ProductRepository productRepository;

    @Override
    public CartResponseDTO getCartByUserId(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với phone: "+phone));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+phone));

        return cartMapper.toResponseDTO(cart);
    }

    @Override
    public CartResponseDTO addProductInCart(String phone, UUID productId) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với phone: "+phone));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+phone));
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

        return cartMapper.toResponseDTO(cartRepository.save(cart));
    }
}
