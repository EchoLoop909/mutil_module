package bkav.com.springboot.models.Dto.SsoDto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SyncInfo {
    private int  successInfo;
    private int exitedInfo;
    private int  failInfo;
    private long  totalInfo;
    private long syncedInfo ;
}
