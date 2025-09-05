package bkav.com.springboot.models.ExcelDTO;

import lombok.Data;

import java.util.List;

@Data
public class Fail {
   private  List<Integer> listRow ;
   private  int total;
}
