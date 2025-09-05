package bkav.com.springboot.models.Dto.DynamicDto;

import lombok.Data;

@Data
public class DynamicContactUpdateDto {
    private Long id;
    private String name;
    private String inCharge;
    private String domain;
    private String domainNew;
    private String email;
    private String address;
    private String telephone;
    private String fax;
    private String website;
    private String type;
    private Long parent;
    private String version;
    private boolean status;
    private boolean agency;
    private boolean receiveNotify;
    private boolean sendToVPCP;
    private boolean integratorCenter;
    private boolean is_egov;
    private String contact_egov;
    private boolean btn_sendmail;
    private boolean send_vpcp_new;
    private String email_received_notify;

}
