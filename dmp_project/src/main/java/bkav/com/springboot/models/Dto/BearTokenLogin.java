package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.User;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BearTokenLogin {

  private  String address;
  private  String userName;
  private  String token;
  private User users;
  private String session_state ;
  private  String organDomain = "admin";
  private String tenant ;
  private List<String> roles;
  private LocalDateTime tokenExpireTime;
  private LocalDateTime currentTime;
  private String tenantName;
}
