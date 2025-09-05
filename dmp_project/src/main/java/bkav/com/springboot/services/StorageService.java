package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    ResponseEntity<?> createFileOrFolder(CreateFileOrFolderDto dto, String ip);

    ResponseEntity<?> getStoragePathTree(String pathId, String ip);


    ResponseEntity<?> move (MoveRequestDto request, String ip) throws Exception;

    ResponseEntity<?> rename(RenameRequestDto request, String ip);

    ResponseEntity<?> delete(DeleteDtoV2 dto, String ip);


    ResponseEntity<?> uploadFileToHDFS(MultipartFile file, String id,boolean overwrite, String ip);

    ResponseEntity<?> downloadFileById(String id,String ip);
    ResponseEntity<?> getStoragePathTreeById(String pathId, String ip);
}
