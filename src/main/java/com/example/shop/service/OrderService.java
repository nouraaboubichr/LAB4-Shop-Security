package com.example.shop.service;

import com.example.shop.dto.*;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;
import com.example.shop.entity.Product;
import com.example.shop.entity.User;
import com.example.shop.repository.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service @Transactional(readOnly=true)
public class OrderService {
    private final OrderRepository orders;
    private final ProductRepository products;
    private final UserRepository users;
    public OrderService(OrderRepository orders,ProductRepository products,UserRepository users){
        this.orders=orders;this.products=products;this.users=users;
    }
    @Transactional public OrderDto createOrder(String username,OrderRequest request){
        User user=users.findByUsername(username).orElseThrow(()->new EntityNotFoundException("Utilisateur introuvable"));
        Order order=new Order();order.setUser(user);
        Map<Long,Integer> quantities=new LinkedHashMap<>();
        request.productIds().forEach(id->quantities.merge(id,1,Integer::sum));
        quantities.forEach((id,quantity)->{
            Product p=products.findById(id).orElseThrow(()->new EntityNotFoundException("Produit introuvable : "+id));
            order.addItem(new OrderItem(null,p,quantity,order));
        });
        return toDto(orders.saveAndFlush(order));
    }
    public List<OrderDto> findAll(){return orders.findAll(Sort.by("id")).stream().map(this::toDto).toList();}
    public List<OrderDto> findByUsername(String username){return orders.findByUserUsernameOrderByIdAsc(username).stream().map(this::toDto).toList();}
    public OrderDto get(Long id,String username,boolean privileged){
        Order o=find(id);
        if(!privileged && (o.getUser()==null||!username.equals(o.getUser().getUsername())))
            throw new AccessDeniedException("Vous ne pouvez consulter que vos commandes");
        return toDto(o);
    }
    @Transactional public void delete(Long id){orders.delete(find(id));}
    private Order find(Long id){return orders.findById(id).orElseThrow(()->new EntityNotFoundException("Commande introuvable : "+id));}
    private OrderDto toDto(Order o){return new OrderDto(o.getId(),o.getOrderDate(),o.getUser()==null?null:o.getUser().getUsername(),
        o.getItems().stream().map(i->new OrderItemDto(i.getId(),i.getProduct().getId(),i.getQuantity())).toList());}
}
