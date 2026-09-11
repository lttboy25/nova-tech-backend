package nhom11.nova.service.impl;

import lombok.RequiredArgsConstructor;
import nhom11.nova.dto.cart.CartItemResponseDTO;
import nhom11.nova.dto.cart.CartResponseDTO;
import nhom11.nova.entity.Cart;
import nhom11.nova.entity.CartItem;
import nhom11.nova.entity.User;
import nhom11.nova.mapper.CartMapper;
import nhom11.nova.repository.CartRepository;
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

    @Override
    public CartResponseDTO getCartByUserId(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(()->new RuntimeException("Không tìm thấy user với id: "+userId));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(()->new RuntimeException("Không tìm thấy cart của user với id: "+userId));

        return cartMapper.toResponseDTO(cart);
    }
}
