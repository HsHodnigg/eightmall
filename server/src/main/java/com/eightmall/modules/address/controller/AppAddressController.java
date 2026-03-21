package com.eightmall.modules.address.controller;

import com.eightmall.common.annotation.AppAuthRequired;
import com.eightmall.common.exception.UnauthorizedException;
import com.eightmall.common.security.AuthContext;
import com.eightmall.common.security.AuthUser;
import com.eightmall.modules.address.dto.AddressResponse;
import com.eightmall.modules.address.dto.AppAddressSaveRequest;
import com.eightmall.modules.address.service.AddressService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/app/addresses")
@AppAuthRequired
public class AppAddressController {

    private final AddressService addressService;

    public AppAddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public List<AddressResponse> list() {
        return addressService.list(requireUserId());
    }

    @GetMapping("/default")
    public AddressResponse getDefault() {
        return addressService.getDefault(requireUserId());
    }

    @GetMapping("/{id}")
    public AddressResponse detail(@PathVariable Long id) {
        return addressService.getDetail(requireUserId(), id);
    }

    @PostMapping
    public AddressResponse create(@Valid @RequestBody AppAddressSaveRequest request) {
        return addressService.create(requireUserId(), request);
    }

    @PutMapping("/{id}")
    public AddressResponse update(@PathVariable Long id, @Valid @RequestBody AppAddressSaveRequest request) {
        return addressService.update(requireUserId(), id, request);
    }

    @DeleteMapping("/{id}")
    public Boolean delete(@PathVariable Long id) {
        return addressService.delete(requireUserId(), id);
    }

    private Long requireUserId() {
        AuthUser authUser = AuthContext.get();
        if (authUser == null) {
            throw new UnauthorizedException("未登录");
        }
        return authUser.getId();
    }
}
