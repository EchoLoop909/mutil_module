package bkav.com.springboot.models.Dto.ExcelDTO;

import bkav.com.springboot.models.Dto.UserTemplateExcelDto;
import lombok.Data;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Data
public class UserExcelTemplate {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    public static List<UserTemplateExcelDto> userList = new ArrayList<>();





    public  UserExcelTemplate(List<UserTemplateExcelDto> userList) {
        this.userList = userList;
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("employee");
    }
        int dem =1;
    public List<UserTemplateExcelDto> getList() {
        UserTemplateExcelDto user1 = new UserTemplateExcelDto("thangdt",	"Đào Thanh Bình","123abc@A"	,"0912312311",	"Chuyên viên","Nam"	,	"SUPPER,ADMIN,MANAGER");
        UserTemplateExcelDto user2 = new UserTemplateExcelDto( "khanhnt",	"Nguyễn Thanh Khánh",	"123abc@A", 	"0343213213" , 	"Nhân viên", 	"Nam", 	"SUPPER,ADMIN,MANAGER");
        UserTemplateExcelDto user3 = new UserTemplateExcelDto("thaodx", 	"Đào Xuân Thảo"	, "123abc@A" ,	"0123456789" ,	"Chuyên viên" ,	"Nam"	,"SUPPER,ADMIN,MANAGER");
        this.userList.add(user1);
        this.userList.add(user2);
        this.userList.add(user3);
        return this.userList;
    }
    public void export(HttpServletResponse response) throws IOException {
        writeHeaderRow();
        writeDataRow();

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();

    }
    private void writeHeaderRow() {
        dem --;
      if(dem == 0){
          getList();
      }

        Row row = sheet.createRow(0);
        XSSFCellStyle stype = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(15);
        stype.setFont(font);
        Cell cell = row.createCell(0);
        cell.setCellValue("User");
        cell.setCellStyle(stype);
        cell = row.createCell(1);
        cell.setCellValue("Full name");
        cell.setCellStyle(stype);
        cell = row.createCell(2);
        cell.setCellValue("Password");
        cell.setCellStyle(stype);
        cell = row.createCell(3);
        cell.setCellValue("Mobile");
        cell.setCellStyle(stype);
        cell = row.createCell(4);
        cell.setCellValue("Địa chỉ");
        cell.setCellStyle(stype);
        cell = row.createCell(5);
        cell.setCellValue("Giới tính");
        cell.setCellStyle(stype);
        cell = row.createCell(6);
        cell.setCellValue("Quyền");
        cell.setCellStyle(stype);
        cell = row.createCell(7);
    }

    private void writeDataRow() {
        dem --;
        int rowCount = 2;
        XSSFCellStyle stype = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(14);
        stype.setFont(font);
        for (UserTemplateExcelDto user : userList) {
            Row row = sheet.createRow(rowCount++);
            Cell cell = row.createCell(0);
            cell.setCellValue(user.getUsername());
            sheet.autoSizeColumn(0);
            cell.setCellStyle(stype);
            cell = row.createCell(1);
            cell.setCellValue(user.getFullname());
            sheet.autoSizeColumn(1);
            cell.setCellStyle(stype);
            cell = row.createCell(2);
            cell.setCellValue(user.getPassword());
            sheet.autoSizeColumn(2);
            cell.setCellStyle(stype);
            cell = row.createCell(3);
            cell.setCellValue(user.getMobile());
            sheet.autoSizeColumn(3);
            cell.setCellStyle(stype);
            cell = row.createCell(4);
            cell.setCellValue(user.getAddress());
            sheet.autoSizeColumn(4);
            cell.setCellStyle(stype);
            cell = row.createCell(5);
            cell.setCellValue(user.getGender());
            sheet.autoSizeColumn(5);
            cell.setCellStyle(stype);
            cell = row.createCell(6);
             cell.setCellValue(user.getRoles());
            sheet.autoSizeColumn(6);
            cell.setCellStyle(stype);
        }
    }
}
