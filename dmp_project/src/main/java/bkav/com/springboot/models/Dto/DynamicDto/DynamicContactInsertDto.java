package bkav.com.springboot.models.Dto.DynamicDto;


import lombok.Builder;
import lombok.Data;


@Data
@Builder(toBuilder = true)
public class DynamicContactInsertDto {

    private String name;
    private String inCharge;
    private String domain;
    private String domainNew;
    private String email;
    private String address;
    private String telephone;
    private boolean agency;
    private boolean receiveNotify;
    private boolean sendToVPCP;
    private boolean send_vpcp_new;
    private String email_received_notify;
}
