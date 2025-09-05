package bkav.com.springboot.services.DataSource;

public interface DataFieldService {

    Object getList(Long id, int pageIdx, int pageSize, String ip);
}
