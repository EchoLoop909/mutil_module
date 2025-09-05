package bkav.com.springboot.payload.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

import bkav.com.springboot.models.Dto.FileUserExcel;
import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.repository.RoleRepository;
import org.jxls.common.Context;
import org.jxls.util.JxlsHelper;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.apache.poi.ss.usermodel.Cell;

@Service
public class ExcelHelper {
    @Autowired
    private RoleRepository roleRepository;



    static Object getCellValue(Cell cell) {
        CellType cellType = cell.getCellTypeEnum();
        Object cellValue = null;
        switch (cellType) {
            case BOOLEAN:
                cellValue = cell.getBooleanCellValue();
                break;
            case FORMULA:
                Workbook workbook = cell.getSheet().getWorkbook();
                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
                cellValue = evaluator.evaluate(cell).getNumberValue();
                break;
            case NUMERIC:
                cellValue = cell.getNumericCellValue();
                break;
            case STRING:
                cellValue = cell.getStringCellValue();
                break;
            case _NONE:
            case BLANK:
            case ERROR:
                break;
            default:
                break;
        }

        return cellValue;
    }

    private static Workbook getWorkbook(InputStream inputStream, String excelFilePath) throws IOException {
        Workbook workbook = null;
        if (excelFilePath.endsWith("xlsx")) {
            workbook = new XSSFWorkbook(inputStream);
        } else if (excelFilePath.endsWith("xls")) {
            workbook = new HSSFWorkbook(inputStream);
        } else {
            throw new IllegalArgumentException("The specified file is not Excel file");
        }
        return workbook;
    }


    public static void getDepartmentTemplate(HttpServletResponse resp) throws IOException {
        try (InputStream is = new ClassPathResource(".\\fileexcel\\excel-template-department.xlsx").getInputStream();
             ServletOutputStream outputStream = resp.getOutputStream()) {
            Context context = new Context();
            JxlsHelper.getInstance().processTemplate(is, outputStream, context);
        }
    }
    public static InputStreamResource getDepartmentTemplate1(HttpServletResponse resp) throws IOException {
        try {
            String path = "./fileexcel/excel-template-department.xlsx";
            File file = new File(path);
            InputStream inputStream = new FileInputStream(file);
            InputStreamResource inputStreamResource = new InputStreamResource(inputStream);
            return inputStreamResource;
        }catch (Exception e){
            throw new RuntimeException("fail to parse Excel file: " + e.getMessage());
        }

    }
    public static String TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    static String USERSHEET = "employee";
    static String UserInDeptSheet = "userInDept";
    public static boolean hasExcelFormat(MultipartFile file) throws IOException {

        if (!TYPE.equals(file.getContentType())) {
            return false;
        }

        return true;
    }
    public static boolean hasCorrectSheet(MultipartFile file) throws IOException {
        InputStream iss = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(iss);
        if(workbook.getSheetAt(0).equals(workbook.getSheet(USERSHEET))){
            return true;
        }
        return false;
    }
    public static boolean hasCorrectUIDSheet(MultipartFile file) throws IOException {
        InputStream iss = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(iss);
        if(workbook.getSheetAt(0).equals(workbook.getSheet(UserInDeptSheet))){
            return true;
        }
        return false;
    }
    public  List<FileUserExcel>  getListFileUserExcel(InputStream is){
        try {
            Workbook workbook = new XSSFWorkbook(is);
            Sheet sheet = workbook.getSheet(USERSHEET);
            Iterator<Row> rows = sheet.iterator();
            List<FileUserExcel> listUser = new ArrayList<>();
            int rowNumber = 0;

            while (rows.hasNext()){
                Row currentRow =rows.next();
                // skip header
                if (rowNumber == 0) {
                    rowNumber++;
                    continue;
                }
                Iterator<Cell> cellInRow = currentRow.iterator();
                FileUserExcel userEntries = new FileUserExcel();


                int celIdx = 0;
                while (cellInRow.hasNext()){
                    Cell currentCell = cellInRow.next();
                    switch (celIdx){
                        case 0:
                            userEntries.setUsername(String.valueOf(currentCell.getStringCellValue()));
                            String email = String.valueOf(currentCell.getStringCellValue()) +"@gmail.com";
                            userEntries.setEmail(email);
                            break;
                        case 1:
                            userEntries.setFullname(String.valueOf(currentCell.getStringCellValue()));
                            break;
                        case 2:
                            userEntries.setPassword(String.valueOf(currentCell.getStringCellValue()));
                            break;
                        case 3:
                            userEntries.setMobile(String.valueOf(currentCell.getStringCellValue()));
                            break;
                        case 4:
                            userEntries.setAddress(String.valueOf(currentCell.getStringCellValue()));
                            break;
                        case 5: {
                            if (String.valueOf(currentCell.getStringCellValue()).equals("Nam")) {
                                userEntries.setGender(true);
                            }
                            else if (String.valueOf(currentCell.getStringCellValue()).equals("Nu"))
                                userEntries.setGender(false);
                            else {
                                userEntries.setGender(null);
                            }
                            break;
                        }
                        case 6:{
                            String listRoleName = String.valueOf(currentCell.getStringCellValue());
                            String arrayRole[] = listRoleName.split(",");
                            List<RoleGroup> listRole = roleRepository.findAll();
                            // System.out.println(listRole);
                            System.out.println(listRole);
                            Set<Long> setRole = new HashSet<>();

                            for (int i = 0; i < arrayRole.length; i++) {
                                for (RoleGroup r:listRole
                                ) {
                                    if(r.getName().equals(arrayRole[i])){
                                        setRole.add(r.getId());
                                    }
                                }
                            }
                            userEntries.setRoles(setRole);
                            break;
                        }
                        default:
                            break;
                    }
                    celIdx++;
                }
                listUser.add(userEntries);

            }
            workbook.close();

            return listUser;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
