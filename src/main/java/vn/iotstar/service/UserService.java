package vn.iotstar.service;

import vn.iotstar.dto.UserDTO;

import java.util.List;

public interface UserService {
    UserDTO findById(Long id);
    List<UserDTO> findAll();
}
