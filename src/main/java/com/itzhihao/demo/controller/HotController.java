package com.itzhihao.demo.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.itzhihao.demo.model.SpaceFile;
import com.itzhihao.demo.model.UserSpace;
import com.itzhihao.demo.service.FileService;
import com.itzhihao.demo.service.SpaceService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/hot")
public class HotController {

    private final SpaceService spaceService;
    private final FileService fileService;

    public HotController(SpaceService spaceService, FileService fileService) {
        this.spaceService = spaceService;
        this.fileService = fileService;
    }

    @GetMapping
    public String hotBoard(Model model, HttpSession session) {
        List<UserSpace> topSpaces = spaceService.listTopSpaces(10);
        List<SpaceFile> previewImages = fileService.listPublicPreviewFiles("image", 5);
        List<SpaceFile> previewAudios = fileService.listPublicPreviewFiles("audio", 5);
        List<SpaceFile> previewVideos = fileService.listPublicPreviewFiles("video", 5);
        model.addAttribute("topSpaces", topSpaces);
        model.addAttribute("previewImages", previewImages);
        model.addAttribute("previewAudios", previewAudios);
        model.addAttribute("previewVideos", previewVideos);
        return "hot/index";
    }
}


