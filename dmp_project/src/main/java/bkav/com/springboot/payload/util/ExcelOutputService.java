package bkav.com.springboot.payload.util;


import bkav.com.springboot.payload.response.SimpleGetDataResponse;
import jxl.CellView;
import jxl.Workbook;
import jxl.write.*;

import javax.servlet.http.HttpServletResponse;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelOutputService {
    private static final String FILE_NAME_TEMP = "Excel_Output_%s.xls";

    public WritableWorkbook createExcelOutputExcel(HttpServletResponse response, SimpleGetDataResponse data, List<String> header, List<String> header_name) {
        String fileName = String.format(FILE_NAME_TEMP, Utilss.current_yyyyMMdd_Date());
        WritableWorkbook writableWorkbook = null;
        try {
            response.setContentType("application/bdx.ms-excel");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

            writableWorkbook = Workbook.createWorkbook(response.getOutputStream());


            WritableSheet excelOutputsheet = writableWorkbook.createSheet("Data", 0);

            Set<String> setfields = new HashSet<>();

            // duyet it nhat 10 record dau tien de lay du fields lam header
            for (int i = 0; i < data.getData().size() && i < 10; i++) {
                data.getData().get(i).keySet().forEach(f -> setfields.add(f));
            }

            List<String> fields = new ArrayList<String>(setfields);
            List<String> subfields = new ArrayList<>();

            System.out.println(fields);
            System.out.println(subfields);
            addExcelOutputHeader(excelOutputsheet, header_name);
            writeExcelOutputData(excelOutputsheet, data, header);

            writableWorkbook.write();
            writableWorkbook.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return writableWorkbook;
    }

    private void addExcelOutputHeader(WritableSheet sheet, List<String> fields)
            throws WriteException {
        int count = 0;
        CellView cv = new CellView();
        cv.setAutosize(true);

        WritableFont cellFont = new WritableFont(WritableFont.TIMES, 13, WritableFont.BOLD);
        WritableCellFormat cellFormat = new WritableCellFormat(cellFont);

        for (String field : fields) {
            System.out.println(field);
            sheet.addCell(new Label(count++, 0, field, cellFormat));

        }
    }

    private void writeExcelOutputData(WritableSheet sheet, SimpleGetDataResponse data, List<String> fields)
            throws WriteException {
        WritableFont cellFont = new WritableFont(WritableFont.TIMES, 10);
        WritableCellFormat cellFormat = new WritableCellFormat(cellFont);
        for (int i = 0; i < data.getData().size(); i++) {
            int row = i + 1;
            Map<String, Object> rowData = data.getData().get(i);
            for (int col = 0; col < fields.size(); col++) {
                try {
                    if (rowData.get(fields.get(col)).toString().equals("male")) {
                        sheet.addCell(new Label(col, row, "Nam", cellFormat));
                    } else if (rowData.get(fields.get(col)).toString().equals("female")) {
                        sheet.addCell(new Label(col, row, "Nữ", cellFormat));
                    } else if (rowData.get(fields.get(col)).toString().equals("other")) {
                        sheet.addCell(new Label(col, row, "Khác", cellFormat));
                    } else if (rowData.get(fields.get(col)).toString().equals("false")) {
                        sheet.addCell(new Label(col, row, "Không", cellFormat));
                    } else if (rowData.get(fields.get(col)).toString().equals("true")) {
                        sheet.addCell(new Label(col, row, "Có", cellFormat));
                    } else if (fields.get(col).equals("healthstatus")) {
                        if (rowData.get(fields.get(col)).toString().equals("0")) {
                            sheet.addCell(new Label(col, row, "Bình thường", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("1")) {
                            sheet.addCell(new Label(col, row, "Lo lắng về sức khỏe", cellFormat));
                        }
                    } else if (fields.get(col).equals("type")) {
                        if (rowData.get(fields.get(col)).toString().equals("0")) {
                            sheet.addCell(new Label(col, row, "Tự khai", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("1")) {
                            sheet.addCell(new Label(col, row, "Khai hộ", cellFormat));
                        }
                    } else if (fields.get(col).equals("time_declaration") || fields.get(col).equals("createtime")) {
                        try {


                            DecimalFormat dec = new DecimalFormat("##########");
                            long TIME = Long.parseLong(dec.format(rowData.get(fields.get(col))));
                            //long timestamp = Long.parseLong(TIME);


                            Date date = new Date(TIME);


                            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            sheet.addCell(new Label(col, row, formatter.format(date), cellFormat));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else if (fields.get(col).equals("vehicletype")) {
                        if (rowData.get(fields.get(col)).toString().equals("1")) {
                            sheet.addCell(new Label(col, row, "Máy bay", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("2")) {
                            sheet.addCell(new Label(col, row, "Xe khách", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("3")) {
                            sheet.addCell(new Label(col, row, "Tàu hỏa", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("4")) {
                            sheet.addCell(new Label(col, row, "Tàu thuyền", cellFormat));
                        }
                        if (rowData.get(fields.get(col)).toString().equals("5")) {
                            sheet.addCell(new Label(col, row, "Cá nhân", cellFormat));
                        }
                    } else {
                        sheet.addCell(new Label(col, row, rowData.get(fields.get(col)).toString(), cellFormat));
                    }

                } catch (Exception e) {
                    sheet.addCell(new Label(col, row, ""));
                }
            }
        }

    }

    public static void main(String[] args) {
        DecimalFormat dec = new DecimalFormat("##########");
        long TIME = Long.parseLong(dec.format(1636515508));
        //long timestamp = Long.parseLong(TIME);
        Date date = new Date(TIME);
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        System.out.println(formatter.format(date));
    }

}

