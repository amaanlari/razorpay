package com.lari.razorpaybackend.merchant.service;

import com.lari.razorpaybackend.merchant.dto.LoginRequest;
import com.lari.razorpaybackend.merchant.dto.LoginResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

import com.lari.razorpaybackend.merchant.dto.MerchantResponse;
import com.lari.razorpaybackend.merchant.dto.MerchantSignupRequest;

public interface AuthService {

    MerchantResponse signup(MerchantSignupRequest request);

    LoginResponse login(LoginRequest request);
}
