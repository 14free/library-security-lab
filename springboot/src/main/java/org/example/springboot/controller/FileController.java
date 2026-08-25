package org.example.springboot.controller;


import org.example.springboot.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;

@CrossOrigin
@RestController
@RequestMapping("/file")
public class FileController {

    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file , HttpServletRequest request){
        try{
            String fileName = file.getOriginalFilename();
            String uploadPath = request.getServletContext().getRealPath("/uploads/");
            File dest = new File(uploadPath+File.separator+fileName);

            if (!dest.getParentFile().exists()){
                dest.getParentFile().mkdirs();
            }
            file.transferTo(dest);
            return Result.success("/uploads/"+fileName);
        }
        catch (Exception e){
            e.printStackTrace();
            return Result.error("上传失败："+e.getMessage());

        }
    }

    /*


    private static final List<String>ALLOWED_SUFFIX = Arrays.asList("jpg","jpeg","png","gif");
    private static final List<String>ALLOWED_MIME = Arrays.asList("image/jpeg","image/png","image/gif");
    @PostMapping("/upload")
    public Result uploadSafe(@RequestParam("file")MultipartFile file){
        try {
            String originalName = file.getOriginalFilename();
            if (originalName == null || !originalName.contains(".")){
                return Result.error("上传失败：文件名不能为空或者包含非法字符");
            }

            String suffix = originalName.substring(originalName.lastIndexOf(".")+1).toLowerCase();

            if (!ALLOWED_SUFFIX.contains(suffix)||!ALLOWED_MIME.contains(file.getContentType())){
                return Result.error("只允许上传jpg/png/gif图片");
            }

            byte[] header = file.getBytes();
            if (header.length<4) return Result.error("文件异常");

            String magic = bytesToHex(Arrays.copyOfRange(header,0,4));
            if (!magic.startsWith("ffd8")&& !magic.startsWith("89504e47") && !magic.startsWith("47494638")){
                return Result.error("文件类型不匹配");
            }

            String newName = UUID.randomUUID().toString()+"."+suffix;

            String uploadPath = "E:/Code/Library/uploads/images/";
            File dest = new File(uploadPath+newName);
            dest.getParentFile().mkdirs();
            file.transferTo(dest);

            //返回静态资源映射路径  不暴露真实的物理路径
            return Result.success("/static/images/"+newName);
        }
        catch (Exception e){
            e.printStackTrace();
            return Result.error("上传失败："+e.getMessage());

        }


    }
    private static String bytesToHex(byte[] bytes){
        StringBuilder sb = new StringBuilder();
        for (byte b: bytes){
            sb.append(String.format("%02x",b));
        }
        return sb.toString();
    }
    */
}
