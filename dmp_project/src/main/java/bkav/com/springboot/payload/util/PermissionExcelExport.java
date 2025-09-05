package bkav.com.springboot.payload.util;

import bkav.com.springboot.models.Entities.Permission;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public class PermissionExcelExport {
    private XSSFWorkbook workbook;
    private XSSFSheet sheet;
    private List<Permission> permissionList;


    public PermissionExcelExport(List<Permission> permissionList) {
        this.permissionList = permissionList;
        workbook = new XSSFWorkbook();
        sheet = workbook.createSheet("Permission");

    }


    private void writeHeaderRow() {
        Row row = sheet.createRow(1);
        Row row1 = sheet.createRow(0);
        XSSFCellStyle stype = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(16);
        stype.setFont(font);

        Cell cell1 = row1.createCell(2);
        cell1.setCellValue("Bảng thống kê Permission");
        sheet.autoSizeColumn(0);
        cell1.setCellStyle(stype);

        Cell cell = row.createCell(0);
        cell.setCellValue("STT");
        cell.setCellStyle(stype);

        cell = row.createCell(1);
        cell.setCellValue("Name Permission");
        cell.setCellStyle(stype);

        cell = row.createCell(2);
        cell.setCellValue("Module Permission");
        cell.setCellStyle(stype);

        cell = row.createCell(3);
        cell.setCellValue("Description");
        cell.setCellStyle(stype);

    }

    private void writeHeaderRow1() {
        Row row = sheet.createRow(0);
        XSSFCellStyle stype = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setBold(true);
        font.setFontHeight(16);
        stype.setFont(font);

        Cell cell = row.createCell(0);
        cell.setCellValue("STT");
        cell.setCellStyle(stype);
        sheet.autoSizeColumn(0);

        cell = row.createCell(1);
        cell.setCellValue("Name");
        cell.setCellStyle(stype);
        sheet.autoSizeColumn(1);

        cell = row.createCell(2);
        cell.setCellValue("Module Permission");
        sheet.autoSizeColumn(2);
        cell.setCellStyle(stype);

        cell = row.createCell(3);
        cell.setCellValue("Description");
        sheet.autoSizeColumn(3);
        cell.setCellStyle(stype);


    }

    private void writeDataRow() {
        int rowCount = 2;
        int stt = 1;
        XSSFCellStyle stype = workbook.createCellStyle();
        XSSFFont font = workbook.createFont();
        font.setFontHeight(14);
        stype.setFont(font);
        for (Permission per : permissionList) {
            Row row = sheet.createRow(rowCount++);
            Cell cell = row.createCell(0);
            cell.setCellValue(stt++);
            sheet.autoSizeColumn(0);
            cell.setCellStyle(stype);

            cell = row.createCell(1);
            cell.setCellValue(per.getNamePermission());
            sheet.autoSizeColumn(1);
            cell.setCellStyle(stype);

            cell = row.createCell(2);
            cell.setCellValue(per.getModulePermission());
            sheet.autoSizeColumn(2);
            cell.setCellStyle(stype);

            cell = row.createCell(3);
            cell.setCellValue(per.getDescription());
            sheet.autoSizeColumn(3);
            cell.setCellStyle(stype);
        }
    }
    private void writeDataRow1() {

    }


    public void export(HttpServletResponse response) throws IOException {
        writeHeaderRow();
        writeDataRow();

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();

    }

    public void export1(HttpServletResponse response) throws IOException {
        writeHeaderRow1();
        writeDataRow1();

        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();

    }
}
