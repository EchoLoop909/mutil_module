package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

public class ListStatusResponse {
    private FileStatuses FileStatuses;

    @JsonProperty("FileStatuses")
    public FileStatuses getFileStatuses() {
        return FileStatuses;
    }

    @JsonProperty("FileStatuses")
    public void setFileStatuses(FileStatuses fileStatuses) {
        this.FileStatuses = fileStatuses;
    }

    public static class FileStatuses {
        private List<FileStatus> FileStatus;

        @JsonProperty("FileStatus")
        public List<FileStatus> getFileStatus() {
            return FileStatus != null ? FileStatus : new ArrayList<>();
        }

        @JsonProperty("FileStatus")
        public void setFileStatus(List<FileStatus> fileStatus) {
            this.FileStatus = fileStatus;
        }

        public static class FileStatus {
            private String pathSuffix;
            private String type;
            private long length;
            private String owner;
            private String group;
            private String permission;
            private long accessTime;
            private long modificationTime;
            private long blockSize;
            private int replication;

            @JsonProperty("pathSuffix")
            public String getPathSuffix() {
                return pathSuffix;
            }

            @JsonProperty("pathSuffix")
            public void setPathSuffix(String pathSuffix) {
                this.pathSuffix = pathSuffix;
            }

            @JsonProperty("type")
            public String getType() {
                return type;
            }

            @JsonProperty("type")
            public void setType(String type) {
                this.type = type;
            }

            @JsonProperty("length")
            public long getLength() {
                return length;
            }

            @JsonProperty("length")
            public void setLength(long length) {
                this.length = length;
            }

            @JsonProperty("owner")
            public String getOwner() {
                return owner;
            }

            @JsonProperty("owner")
            public void setOwner(String owner) {
                this.owner = owner;
            }

            @JsonProperty("group")
            public String getGroup() {
                return group;
            }

            @JsonProperty("group")
            public void setGroup(String group) {
                this.group = group;
            }

            @JsonProperty("permission")
            public String getPermission() {
                return permission;
            }

            @JsonProperty("permission")
            public void setPermission(String permission) {
                this.permission = permission;
            }

            @JsonProperty("accessTime")
            public long getAccessTime() {
                return accessTime;
            }

            @JsonProperty("accessTime")
            public void setAccessTime(long accessTime) {
                this.accessTime = accessTime;
            }

            @JsonProperty("modificationTime")
            public long getModificationTime() {
                return modificationTime;
            }

            @JsonProperty("modificationTime")
            public void setModificationTime(long modificationTime) {
                this.modificationTime = modificationTime;
            }

            @JsonProperty("blockSize")
            public long getBlockSize() {
                return blockSize;
            }

            @JsonProperty("blockSize")
            public void setBlockSize(long blockSize) {
                this.blockSize = blockSize;
            }

            @JsonProperty("replication")
            public int getReplication() {
                return replication;
            }

            @JsonProperty("replication")
            public void setReplication(int replication) {
                this.replication = replication;
            }
        }
    }
}