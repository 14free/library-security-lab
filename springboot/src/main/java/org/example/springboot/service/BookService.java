package org.example.springboot.service;

import org.example.springboot.mapper.BookMapper;
import org.example.springboot.entity.Book;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class BookService {
    @Resource
    private BookMapper bookMapper;
    /**
     * 查询全部图书（不带搜索条件时调用）
     */
    public List<Book> getBook() {
        return bookMapper.selectAll();
    }

    public List<Book> searchBooks(String bookName, String author) {

        boolean nameEmpty = (bookName == null || bookName.trim().isEmpty());
        boolean authorEmpty = (author == null || author.trim().isEmpty());

        if (nameEmpty && authorEmpty) {
            return bookMapper.selectAll();
        }

        // 通配符 % 写在 Mapper 的 SQL 里（'%${bookName}%'），这里不做处理
        return bookMapper.searchBooksVuln(
                nameEmpty ? "%" : bookName,
                authorEmpty ? "%" : author
        );
    }
    /* 修复版
    在 Java 层拼接通配符，SQL 使用 #{} 预编译
    return bookMapper.searchBooksSafe(
            nameEmpty ? "%" : "%" + bookName + "%",
            authorEmpty ? "%" : "%" + author + "%"
    );
    */

}
