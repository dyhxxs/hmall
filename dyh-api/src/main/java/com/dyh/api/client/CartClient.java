package com.dyh.api.client;



import com.dyh.api.dto.ItemDTO;
import com.dyh.api.dto.OrderDetailDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;

@FeignClient("cart-service")
public interface CartClient {
    @DeleteMapping("/carts")
     void deleteCartItemByIds(@RequestParam("ids") Collection<Long> ids);

    }

