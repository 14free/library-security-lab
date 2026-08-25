package org.example.springboot.controller;

import org.example.springboot.common.Result;
import org.example.springboot.service.UserService;
import org.example.springboot.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@CrossOrigin
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody User user, HttpServletRequest  request) {
        try{
            User loginUser = userService.login(user.getUsername(),user.getPassword());
            if(loginUser!=null){
                HttpSession session = request.getSession();
                session.setAttribute("loginUser",loginUser);
                //【漏洞代码】敏感信息泄露
                return Result.success(loginUser);//直接返回
                /*
                 修复版  DTO脱敏
                 UserDTO userDTO=new UserDTO();
                 userDTO.setId(loginUser.getId());
                 userDTO.setUsername(loginUser.getUsername());
                 userDTO.setRole("user");
                 return Result.success(userDTO);
                 */
            }
            else{
                return Result.error("用户名或密码错误");
            }
        }
        catch (Exception e){
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        try{
            User registeredUser=userService.register(user);
            registeredUser.setPassword(null);
            return Result.success(registeredUser);
        }catch(Exception e){
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
/**
 * 根据id查询用户信息
 */
    @GetMapping("/{id}")
    public Result getUserById(@PathVariable Integer id) {
        try {
            User user = userService.getUserById(id);
            if (user != null) {
                user.setPassword(null);
                return Result.success(user);
            } else {
                return Result.error("用户不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
}
