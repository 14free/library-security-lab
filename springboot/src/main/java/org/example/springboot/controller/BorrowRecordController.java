package org.example.springboot.controller;

import org.example.springboot.common.Result;
import org.example.springboot.entity.BorrowRecord;
import org.example.springboot.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/borrow")
public class BorrowRecordController {
    
    @Autowired
    private BorrowRecordService borrowRecordService;
/**
 * 水平越权 1 查询我的记录表
 */
    @GetMapping("/records")
    public Result getBorrowRecords(@RequestParam Integer userId) {
        try {
            //直接用的前端传来的  没有判断用户  直接改URL里的userId=2 就能看别人记录
            List<BorrowRecord> records = borrowRecordService.getBorrowRecordsByUserId(userId);
            return Result.success(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取借阅记录失败: " + e.getMessage());
        }
    }
    /*
    @GetMapping("/records")
public Result getBorrowRecords(HttpServletRequest request) {
    // 修复：从 Session 中获取当前登录用户的真实 ID
    HttpSession session = request.getSession();
    User currentUser = (User) session.getAttribute("loginUser");

    if (currentUser == null) {
        return Result.error("请先登录");
    }

    // 不管前端穿什么 都用currentUser.getId()查
    List<BorrowRecord> records = borrowRecordService.getBorrowRecordsByUserId(currentUser.getId());
    return Result.success(records);
}

     */

    /*水平越权 2 查询单条查阅记录
    * 只按id查 没记录owner
    * */
    @GetMapping("/record/{id}")
    public Result getBorrowRecordDetail(@PathVariable Integer id, HttpServletRequest request) {
        try {
            //只要ID对就返回
            BorrowRecord record = borrowRecordService.getBorrowRecordById(id);
            return Result.success(record);
        }
        /*修复版  1、必须登录  2、登录用户只能查看自己的借阅记录
        HttpSession session = request.getSession();
        User currentUser = (User)session.getAttribute("loginUser");
        if (currentUser == null) {
            return Result.error("请先登录");
        }
        BorrowRecord record = borrowRecordService.getBorrowRecordById(id);
        if (record == null) {
           return Result.error("借阅记录不存在");
        }

        if(!record.getUserId().equals(currentUser.getId())){
          return Result.error("无权查看该借阅记录");
        }
        return Result.success(record);
        */

        catch (Exception e) {
            return Result.error("获取借阅记录详情失败: " + e.getMessage());
        }
    }


    /**
     * 水平越权 3 添加借阅记录
     */
    @PostMapping("/add")
    public Result addBorrow(@RequestBody Map<String, Integer> params) {
        try {
            Integer userId = params.get("userId");
            Integer bookId = params.get("bookId");
            //信任前端传的userId 写入数据库里
            borrowRecordService.addBorrow(userId, bookId);
            return Result.success("借阅成功");
        }
        /*
        修复版 从Session拿UserId 前端的忽略
        HttpSession session = request.getSession();
        User currentUser = (User)session.getAttribute("loginUser");
        if (currentUser == null) {
        return Result.error("请先登录");
        }

        //直接用currentUser.getId()
        borrowRecordService.addBorrow(currentUser.getId(), bookId);
        return Result.success("借阅成功");
        */
        catch (Exception e) {
            return Result.error("借阅失败: " + e.getMessage());
        }
    }
}
