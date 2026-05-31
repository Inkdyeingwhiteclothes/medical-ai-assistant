package com.medical.user.service;

import com.medical.user.dto.LoginDTO;
import com.medical.user.dto.RegisterDTO;

public interface UserService {
    void register(RegisterDTO registerDTO);
    String login(LoginDTO loginDTO);
}
