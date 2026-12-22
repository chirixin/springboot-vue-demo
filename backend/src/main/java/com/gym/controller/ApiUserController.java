package com.gym.controller;

import com.gym.pojo.ClassOrder;
import com.gym.pojo.ClassTable;
import com.gym.pojo.Member;
import com.gym.service.ClassOrderService;
import com.gym.service.ClassTableService;
import com.gym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class ApiUserController {

    @Autowired
    private ClassTableService classTableService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ClassOrderService classOrderService;

    @GetMapping("/toUserInfo")
    public Map<String, Object> toUserInfo(HttpSession session) {
        Member member = (Member) session.getAttribute("user");
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("member", member);
        return resp;
    }

    @GetMapping("/toUpdateInfo")
    public Map<String, Object> toUpdateInfo(HttpSession session) {
        Member member = (Member) session.getAttribute("user");
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("member", member);
        return resp;
    }

    @PostMapping("/updateInfo")
    public ResponseEntity<Map<String, Object>> updateUserInformation(HttpSession session, @Validated Member member) {
        Member member1 = (Member) session.getAttribute("user");
        if (member1 != null && member != null) {
            member.setMemberAccount(member1.getMemberAccount());
            member.setCardClass(member1.getCardClass());
            member.setCardTime(member1.getCardTime());
            member.setCardNextClass(member1.getCardNextClass());
            // 保留原有头像，如果前端没有传 avatar，则不覆盖
            if (member.getAvatar() == null) {
                member.setAvatar(member1.getAvatar());
            }
            memberService.updateMemberByMemberAccount(member);
            session.setAttribute("user", member);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/toUserClass")
    public Map<String, Object> toUserClass(HttpSession session) {
        Member member = (Member) session.getAttribute("user");
        Integer memberAccount = member == null ? null : member.getMemberAccount();
        List<ClassOrder> classOrderList = classOrderService.selectClassOrderByMemberAccount(memberAccount);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("member", member);
        resp.put("classOrderList", classOrderList);
        return resp;
    }

    @PostMapping("/delUserClass")
    public ResponseEntity<Map<String, Object>> deleteUserClass(Integer classOrderId) {
        classOrderService.deleteByClassOrderId(classOrderId);
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/toApplyClass")
    public Map<String, Object> toUserApplyClass(HttpSession session) {
        Member member = (Member) session.getAttribute("user");
        List<ClassTable> classList = classTableService.findAll();

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("member", member);
        resp.put("classList", classList);
        return resp;
    }

    @PostMapping("/applyClass")
    public ResponseEntity<Map<String, Object>> userApplyClass(Integer classId, HttpSession session) {
        ClassTable classTable = classTableService.selectByClassId(classId);
        Member member = (Member) session.getAttribute("user");

        if (classTable == null || member == null) {
            Map<String, Object> resp = new HashMap<>();
            resp.put("success", false);
            resp.put("message", "会话已失效或课程不存在");
            return ResponseEntity.ok(resp);
        }

        String className = classTable.getClassName();
        String coach = classTable.getCoach();
        String classBegin = classTable.getClassBegin();
        String memberName = member.getMemberName();
        Integer memberAccount = member.getMemberAccount();

        ClassOrder classOrder = new ClassOrder(classId, className, coach, memberName, memberAccount, classBegin);

        ClassOrder classOrder1 = classOrderService.selectMemberByClassIdAndMemberAccount(classId, memberAccount);
        if (classOrder1 == null) {
            classOrderService.insertClassOrder(classOrder);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/uploadAvatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(@RequestParam("file") MultipartFile file,
                                                            HttpSession session) {
        Map<String, Object> resp = new HashMap<>();
        try {
            Member member = (Member) session.getAttribute("user");
            if (member == null) {
                resp.put("success", false);
                resp.put("message", "未登录");
                return ResponseEntity.status(401).body(resp);
            }

            // 1. 确定保存目录（使用当前工作目录下的 uploads/avatars）
            String baseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatars";
            File dir = new File(baseDir);
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    throw new IOException("无法创建目录: " + baseDir);
                }
            }

            // 2. 生成文件名
            String originalFilename = file.getOriginalFilename();
            String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + suffix;
            Path filePath = Paths.get(baseDir, fileName);

            // 3. 保存文件
            file.transferTo(filePath.toFile());

            // 4. 构造访问 URL（对应 WebMvcConfig 中映射的 /avatars/**）
            String avatarUrl = "/avatars/" + fileName;

            // 5. 更新数据库
            member.setAvatar(avatarUrl);
            memberService.updateMemberByMemberAccount(member);

            // 6. 更新 Session
            session.setAttribute("user", member);

            resp.put("success", true);
            resp.put("avatar", avatarUrl);
        } catch (Exception e) {
            resp.put("success", false);
            resp.put("message", "上传失败: " + e.getMessage());
            e.printStackTrace(); // 便于调试
        }
        return ResponseEntity.ok(resp);
    }

}