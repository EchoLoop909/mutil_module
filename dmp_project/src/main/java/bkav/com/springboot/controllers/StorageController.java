package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@CrossOrigin("*")
@RestController
@RequestMapping(PathResources.Storage)
public class StorageController {

    @Autowired
    private StorageService storageService;

    @PutMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                        @RequestParam String id,
                                        @RequestParam(name = "overwrite", defaultValue = "false") boolean overwrite,
                                             HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.uploadFileToHDFS(file,id, overwrite,ip);
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadFile(@RequestParam String id,
                                        HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.downloadFileById(id,ip);
    }

    @PostMapping(value = PathResources.MOVE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> move(@RequestBody MoveRequestDto req,
                                    HttpServletRequest httpServletRequest) throws Exception {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) ip = httpServletRequest.getRemoteAddr();
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";
        return storageService.move(req, ip);
    }


    @PostMapping(PathResources.CreateFileOrFolder)
    public ResponseEntity<?> createFileOrFolder(
            @RequestBody CreateFileOrFolderDto dto,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.createFileOrFolder(dto, ip);
    }

    @GetMapping(PathResources.GetFolderAndFilesById)
    public ResponseEntity<?> GetFolderAndFilesById(
            @RequestParam(value = "id") String pathId,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.getStoragePathTreeById(pathId, ip);
    }

    @GetMapping(PathResources.GetFolderAndFiles)
    public ResponseEntity<?> getFileAndFolder(
            @RequestParam(value = "id", required = false) String pathId,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.getStoragePathTree(pathId, ip);
    }


    @PostMapping(PathResources.Rename)
    public ResponseEntity<?> renameFileOrFolder(
            @RequestBody RenameRequestDto dto,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.rename(dto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> deleteFileOrFolder(
            @RequestBody DeleteDtoV2 dto,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return storageService.delete(dto, ip);
    }



}
