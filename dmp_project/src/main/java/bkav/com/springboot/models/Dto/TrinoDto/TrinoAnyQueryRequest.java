package bkav.com.springboot.models.Dto.TrinoDto;

import lombok.Data;

@Data
public class TrinoAnyQueryRequest{
    private String catalog ;
    private   String schema ;
    private String sql ;
}