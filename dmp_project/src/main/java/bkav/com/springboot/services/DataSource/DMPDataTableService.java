package bkav.com.springboot.services.DataSource;


import bkav.com.springboot.models.Dto.DataSourceDto.DataTableSyncDto;
import bkav.com.springboot.models.Entities.DataSource.DMPDataTable;

public interface DMPDataTableService {

    Object getList(Long id, int pageIdx, int pageSize, String ip);

    Object getDataByDataTableId(Long id, int pageIdx, int pageSize, String ip);

    Object search(Long id, String keyword, int pageIdx, int pageSize, String ip);

    Object syncDatasource(DataTableSyncDto dataTableSyncDto, String ip);

    public Boolean insert(DMPDataTable dataTable, String ip);
}
