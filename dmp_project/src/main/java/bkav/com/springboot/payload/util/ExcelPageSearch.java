//package bkav.com.springboot.payload.util;
//
//import bkav.com.springboot.models.Dto.JobtitleExcelDTO;
//import bkav.com.springboot.models.Dto.PageSearchExcelDTO;
//import bkav.com.springboot.models.Dto.PositionInputExcelDto;
//import org.apache.poi.hssf.usermodel.HSSFWorkbook;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.jxls.common.Context;
//import org.jxls.util.JxlsHelper;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.web.multipart.MultipartFile;
//
//import javax.servlet.ServletOutputStream;
//import javax.servlet.http.HttpServletResponse;
//import java.io.IOException;
//import java.io.InputStream;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//
//
//public class ExcelPageSearch {
//
//    public static List<PositionInputExcelDto> readPositionExcel(MultipartFile multipartFile, String excelFile) throws IOException {
//        try {
//            Workbook workbook = new XSSFWorkbook(multipartFile.getInputStream());
//            Sheet sheet = workbook.getSheetAt(0);
//            Iterator<Row> rowIterator = sheet.iterator();
//
//            List<PositionInputExcelDto> positionInputExcelDtoList = new ArrayList<>();
//
//            int ro = 0;
//            while (rowIterator.hasNext()) {
//                Row row = rowIterator.next();
//                if (row.getRowNum() == 0) {
//                    continue;
//                }
//                Iterator<Cell> cellIterator = row.cellIterator();
//                PositionInputExcelDto positionInputExcelDto = new PositionInputExcelDto();
//                while (cellIterator.hasNext()) {
//                    Cell cell = cellIterator.next();
//                    int column = cell.getColumnIndex();
//                    switch (column) {
//                        case 0:
//                            positionInputExcelDto.setName(String.valueOf(getCellValue(cell)));
//                            break;
//                        case 1:
//                            positionInputExcelDto.setShortname(String.valueOf(getCellValue(cell)));
//                            break;
//                    }
//                }
//                positionInputExcelDtoList.add(positionInputExcelDto);
//            }
//
//            workbook.close();
//            workbook.close();
//            return positionInputExcelDtoList;
//        } catch (IOException e) {
//            throw new RuntimeException("fail read: " + e.getMessage());
//        }
//
//    }
//    public static List<JobtitleExcelDTO> readJobtitleExcel(MultipartFile multipartFile, String excelFile) throws IOException {
//        try {
//            Workbook workbook = new XSSFWorkbook(multipartFile.getInputStream());
//            Sheet sheet = workbook.getSheetAt(0);
//            Iterator<Row> rowIterator = sheet.iterator();
//
//            List<JobtitleExcelDTO> jobtitleExcelDTOList = new ArrayList<>();
//
//            int ro = 0;
//            while (rowIterator.hasNext()) {
//                Row row = rowIterator.next();
//                if (row.getRowNum() == 0) {
//                    continue;
//                }
//                Iterator<Cell> cellIterator = row.cellIterator();
//                JobtitleExcelDTO jobtitleExcelDTO = new JobtitleExcelDTO();
//                while (cellIterator.hasNext()) {
//                    Cell cell = cellIterator.next();
//                    int column = cell.getColumnIndex();
//                    switch (column) {
//                        case 0:
//                            jobtitleExcelDTO.setTitleIdHRM(String.valueOf(getCellValue(cell)));
//                            break;
//                        case 1:
//                            jobtitleExcelDTO.setJobTitlesName(String.valueOf(getCellValue(cell)));
//                            break;
//                    }
//                }
//                jobtitleExcelDTOList.add(jobtitleExcelDTO);
//            }
//
//            workbook.close();
//            workbook.close();
//            return jobtitleExcelDTOList;
//        } catch (IOException e) {
//            throw new RuntimeException("fail read: " + e.getMessage());
//        }
//
//    }
//
//    public static List<PageSearchExcelDTO> readPageSearchExcel(MultipartFile multipartFile, String excelFile) throws IOException {
//        try {
//            Workbook workbook = new XSSFWorkbook(multipartFile.getInputStream());
//            Sheet sheet = workbook.getSheetAt(0);
//            Iterator<Row> rowIterator = sheet.iterator();
//
//            List<PageSearchExcelDTO> pageSearchExcelDTOList = new ArrayList<>();
//
//            int ro = 0;
//            while (rowIterator.hasNext()) {
//                Row row = rowIterator.next();
//                if (row.getRowNum() == 0) {
//                    continue;
//                }
//                Iterator<Cell> cellIterator = row.cellIterator();
//                PageSearchExcelDTO pageSearchExcelDTO = new PageSearchExcelDTO();
//                while (cellIterator.hasNext()) {
//                    Cell cell = cellIterator.next();
//                    int column = cell.getColumnIndex();
//                    switch (column) {
//                        case 0:
//                            pageSearchExcelDTO.setName(String.valueOf(getCellValue(cell)));
//                            break;
//                        case 1:
//                            pageSearchExcelDTO.setDescription(String.valueOf(getCellValue(cell)));
//                            break;
//                        case 2:
//                            pageSearchExcelDTO.setSource_es(String.valueOf(getCellValue(cell)));
//                            break;
//                        case 3:
//                            pageSearchExcelDTO.setSearchQuery(String.valueOf(getCellValue(cell)));
//                            break;
//                    }
//                }
//                pageSearchExcelDTOList.add(pageSearchExcelDTO);
//            }
//
//            workbook.close();
//            workbook.close();
//            return pageSearchExcelDTOList;
//        } catch (IOException e) {
//            throw new RuntimeException("fail read: " + e.getMessage());
//        }
//
//    }
//
//    public static Object getCellValue(Cell cell) {
//        CellType cellType = cell.getCellTypeEnum();
//        Object cellValue = null;
//        switch (cellType) {
//            case BOOLEAN:
//                cellValue = cell.getBooleanCellValue();
//                break;
//            case FORMULA:
//                Workbook workbook = cell.getSheet().getWorkbook();
//                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
//                cellValue = evaluator.evaluate(cell).getNumberValue();
//                break;
//            case NUMERIC:
//                cellValue = cell.getNumericCellValue();
//                break;
//            case STRING:
//                cellValue = cell.getStringCellValue();
//                break;
//            case _NONE:
//            case BLANK:
//            case ERROR:
//                break;
//            default:
//                break;
//        }
//
//        return cellValue;
//    }
//
//    private static Workbook getWorkbook(InputStream inputStream, String excelFilePath) throws IOException {
//        Workbook workbook = null;
//        if (excelFilePath.endsWith("xlsx")) {
//            workbook = new XSSFWorkbook(inputStream);
//        } else if (excelFilePath.endsWith("xls")) {
//            workbook = new HSSFWorkbook(inputStream);
//        } else {
//            throw new IllegalArgumentException("The specified file is not Excel file");
//        }
//        return workbook;
//    }
//
//    public static void getPageSearchTemplate(HttpServletResponse resp) throws IOException {
//        try (InputStream is = new ClassPathResource("./../../../excel-template-PageSearch.xlsx").getInputStream();
//             ServletOutputStream outputStream = resp.getOutputStream()) {
//            Context context = new Context();
//            JxlsHelper.getInstance().processTemplate(is, outputStream, context);
//        }
//    }
//}