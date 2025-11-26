package com.itzhihao.demo.controller;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.User;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.SpaceService;
import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/files")
public class FileController {

    private final FileService fileService;
    private final SpaceService spaceService;

    public FileController(FileService fileService, SpaceService spaceService) {
        this.fileService = fileService;
        this.spaceService = spaceService;
    }

    @GetMapping
    public String managerPage(@RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "subCategory", required = false) String subCategory,
                              HttpSession session,
                              Model model) {
        User user = getLoginUser(session);
        List<SpaceFile> files = fileService.listFiles(user, category, subCategory);
        model.addAttribute("files", files);
        model.addAttribute("category", category);
        model.addAttribute("subCategory", subCategory);
        model.addAttribute("user", user);
        return "file/manage";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile multipartFile,
                         @RequestParam(value = "category", required = false) String category,
                         @RequestParam(value = "subCategory", required = false) String subCategory,
                         @RequestParam(value = "isPublic", defaultValue = "true") boolean isPublic,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.uploadFile(user, multipartFile, category, subCategory, isPublic);
            redirectAttributes.addFlashAttribute("message", "文件上传成功");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @PostMapping("/{fid}/delete")
    public String delete(@PathVariable("fid") Long fid,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.deleteFile(user, fid);
            redirectAttributes.addFlashAttribute("message", "文件已删除");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @PostMapping("/{fid}/rename")
    public String rename(@PathVariable("fid") Long fid,
                         @RequestParam("newName") String newName,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.renameFile(user, fid, newName);
            redirectAttributes.addFlashAttribute("message", "文件名已更新");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @PostMapping("/{fid}/category")
    public String changeCategory(@PathVariable("fid") Long fid,
                                 @RequestParam("category") String category,
                                 @RequestParam("subCategory") String subCategory,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.changeCategories(user, fid, category, subCategory);
            redirectAttributes.addFlashAttribute("message", "分类已更新");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @PostMapping("/{fid}/freeze")
    public String freeze(@PathVariable("fid") Long fid,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.freezeFile(user, fid);
            redirectAttributes.addFlashAttribute("message", "文件已冻结");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @PostMapping("/{fid}/unfreeze")
    public String unfreeze(@PathVariable("fid") Long fid,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = getLoginUser(session);
        try {
            fileService.unfreezeFile(user, fid);
            redirectAttributes.addFlashAttribute("message", "文件已解冻");
        } catch (ServiceException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/files";
    }

    @GetMapping("/download/{fid}")
    public ResponseEntity<InputStreamResource> download(@PathVariable("fid") Long fid,
                                                        HttpSession session) throws IOException {
        // 允许游客下载公开文件
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        SpaceFile file;
        try {
            if (user != null) {
                file = fileService.getFileForDownload(user, fid);
            } else {
                // 游客只能下载公开文件
                file = fileService.getFileForPreview(fid, null);
                if (file.getPublicVisible() == null || !file.getPublicVisible()) {
                    throw new ServiceException("该文件为私密文件，请登录后下载");
                }
                // 更新下载统计
                fileService.incrementDownloadCount(fid);
                // 同时更新空间下载总数
                if (file.getSid() != null) {
                    spaceService.increaseDownloadTotal(file.getSid(), 1L);
                }
            }
        } catch (ServiceException ex) {
            throw ex;
        }
        
        Path path = Path.of(file.getFilePath());
        if (!Files.exists(path)) {
            throw new ServiceException("文件已丢失");
        }
        InputStream inputStream = Files.newInputStream(path);
        String encodedName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(inputStream));
    }

    @GetMapping("/preview/{fid}")
    public String preview(@PathVariable("fid") Long fid,
                          HttpSession session,
                          Model model) {
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        SpaceFile file = fileService.getFileForPreview(fid, user);
        model.addAttribute("file", file);
        model.addAttribute("isImage", file.getFileType() != null && file.getFileType().startsWith("image"));
        model.addAttribute("isAudio", file.getFileType() != null && file.getFileType().startsWith("audio"));
        model.addAttribute("isVideo", file.getFileType() != null && file.getFileType().startsWith("video"));
        return "file/preview";
    }

    @GetMapping("/raw/{fid}")
    public ResponseEntity<InputStreamResource> raw(@PathVariable("fid") Long fid,
                                                   HttpSession session) throws IOException {
        User user = session == null ? null : (User) session.getAttribute("loginUser");
        SpaceFile file = fileService.getFileForPreview(fid, user);
        Path path = Path.of(file.getFilePath());
        if (!Files.exists(path)) {
            throw new ServiceException("文件已丢失");
        }
        InputStream inputStream = Files.newInputStream(path);
        MediaType mediaType = file.getFileType() != null ? MediaType.parseMediaType(file.getFileType()) : MediaType.APPLICATION_OCTET_STREAM;
        String encodedName = URLEncoder.encode(file.getFileName(), StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename*=UTF-8''" + encodedName)
                .contentType(mediaType)
                .body(new InputStreamResource(inputStream));
    }

    private User getLoginUser(HttpSession session) {
        User user = (User) session.getAttribute("loginUser");
        if (user == null) {
            throw new ServiceException("请先登录");
        }
        return user;
    }
}


