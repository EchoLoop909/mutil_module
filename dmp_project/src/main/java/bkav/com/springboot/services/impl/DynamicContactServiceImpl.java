package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.DynamicContact;

import bkav.com.springboot.models.Dto.DynamicDto.*;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Dynamic.TokenUtil;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DynamicContactRepository;
import bkav.com.springboot.services.DynamicContactService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.*;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class DynamicContactServiceImpl implements DynamicContactService {
    @Autowired
    ModelMapper modelMapper;

    private Workbook workbook;
    private Sheet sheet;
    private CellStyle headerStyle;
    private XSSFFont font;
    private CellStyle cellStyle;
    private DataFormat fmt;
    private static final Logger logger = LoggerFactory.getLogger(DynamicContactService.class);

    @Autowired
    private DynamicContactRepository dynamicContactRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Override
    public ResponseEntity<?> getList(int page, int size, String name, String domain, String domain_new, Boolean agency, String ip) {
        String content = "admin dynamic contact get list";
        int type = 1;
        try {
            //agency == false == ngoai tinh
            List<DynamicContact> dynamicContacts = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            Page<DynamicContact> pageDynamicContact = dynamicContactRepository.findByNameAndDomainAndDomain_new(name != null ? name.trim() : null, domain != null ? domain.trim() : null,  domain_new != null ? domain_new.trim() : null, agency, paging);
            dynamicContacts = pageDynamicContact.getContent();
            logger.info("get list dynamic contact success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(dynamicContacts, pageDynamicContact.getTotalElements(), pageDynamicContact.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListByActive(int page, int size, Long active, String domain, Boolean agency, String ip) {
//        KhangDT
//        active_type: 1-accept 2-reject 3-cancel
        String content = "admin  dynamic contact get list by active";
        int type = 1;
        try {
            List<DynamicContact> dynamicContactList = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            long totalElements = 0;
            int totalPage = 0;
            Page<DynamicContact> pageDynamicContact = dynamicContactRepository.findAllByActive(active, domain != null ? domain.trim() : null, agency, paging);
            dynamicContactList = pageDynamicContact.getContent();
            totalElements = pageDynamicContact.getTotalElements();
            totalPage = pageDynamicContact.getTotalPages();
            logger.info("get list dynamic contact by active = " + active + " success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(dynamicContactList, totalElements, totalPage, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListByActiveNotApproved(int page, int size, String domain, String ip) {
        String content = "admin dynamic contact get list by active not approved";
        int type = 1;
        try {
            List<DynamicContact> dynamicContactList = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            Page<DynamicContact> pageDynamicContact = dynamicContactRepository.findAllByActiveNotApproved(paging, domain != null ? domain.trim() : null);
            dynamicContactList = pageDynamicContact.getContent();
            logger.info("get list dynamic contact by active = 2 success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(dynamicContactList, pageDynamicContact.getTotalElements(), pageDynamicContact.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> updateActive(DynamicUpdateActiveDto dto, String ip) {
        String content = "admin dynamic contact update active";
        int type = 1;
        try {
            DynamicContact raw = dynamicContactRepository.findbyid(dto.getId());
            if (raw == null) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.NOT_EXITS, true, false));
            } else {
                if (dto.getActive() == 1 || dto.getActive() == 2 || dto.getActive() == 3) {
                    raw.setActive(dto.getActive());
                    raw.setUpdateBy("admin");
                    raw.setModifiedDate(new Date());
                    dynamicContactRepository.save(raw);
                } else {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                    activityLogRepository.save(activityLogSave);
                    return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Active value: 1-Accept 2-Reject 3-Cancel", true, false));
                }
                logger.info("DynamicContact update active success");
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.UPDATE_SUCCESS, true, false));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert(DynamicContactInsertDto dto, String ip) {
        String content = "admin dynamic contact insert";
        int type = 1;
        try {
            DynamicContact dynamicContact_domain = dynamicContactRepository.findByDomainOrDomainNew(dto.getDomain());
            DynamicContact dynamicContact_domain_new = dynamicContactRepository.findByDomainOrDomainNew(dto.getDomainNew());
            if (dynamicContact_domain != null || dynamicContact_domain_new != null) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.badRequest().body(new MessageResponse(Status.DUPLICATE, "Khởi tạo đơn vị thất bại", false, true));
            } else {
                logger.info("Start register to vpcp with organ domain " + dto.getDomain());
                DynamicContact dynamicContact = new DynamicContact();
                dynamicContact.setName(dto.getName());
                dynamicContact.setInCharge(dto.getInCharge());
                dynamicContact.setDomain(dto.getDomain());
                dynamicContact.setDomainNew(dto.getDomainNew());
                dynamicContact.setEmail(dto.getEmail());
                dynamicContact.setAddress(dto.getAddress());
                dynamicContact.setTelephone(dto.getTelephone());
                String token = "";
                dynamicContact.setToken(token);
                dynamicContact.setStatus(true);
                dynamicContact.setAgency(dto.isAgency());
                dynamicContact.setCreateDate(new Date());
                dynamicContact.setModifiedDate(new Date());
                dynamicContact.setReceiveNotify(dto.isReceiveNotify());
                dynamicContact.setSendToVPCP(dto.isSendToVPCP());
                dynamicContact.setSend_vpcp_new(dto.isSend_vpcp_new());
                dynamicContact.setEmail_received_notify(dto.getEmail_received_notify());
                dynamicContact.setActive(2L);
                dynamicContactRepository.save(dynamicContact);
                System.out.println(dynamicContact);
                logger.info("Insert DynamicContact Successfully !");
                return ResponseEntity.badRequest().body(new MessageResponse(Status.SUCCESS, "Khởi tạo đơn vị thành công", false, true));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, "Lỗi ngoại lệ: {0}", false, true));
        }
    }

    @Override
    public ResponseEntity<?> createToken(IdDto dto, String ip) {
        String content = "admin dynamic contact create token";
        int type = 1;
        try {
            DynamicContact raw = dynamicContactRepository.findbyid(dto.getId());
            if (raw == null) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.NOT_EXITS, true, false));
            } else {
                String new_token = TokenUtil.getRandomNumber(raw.getDomain(), raw.getName());
                logger.info("dynamicContact create token success: " + new_token);
                raw.setToken(new_token);
                raw.setModifiedDate(new Date());
                dynamicContactRepository.save(raw);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Create token success", true, false));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public void exportExcel(HttpServletResponse response) throws IOException {
        String content = "admin dynamic contact export excel";
        int type = 1;
        List<DynamicContact> organs = dynamicContactRepository.findAll();
        createOrganExcelHeader();

        CellStyle style = workbook.createCellStyle();
        style.setWrapText(true);
        int numRow = 1;

        for (DynamicContact organ : organs) {
            Row row = sheet.createRow(numRow);

            Cell cell = row.createCell(0);
            cell.setCellValue(numRow);
            cell.setCellStyle(style);

            cell = row.createCell(1);
            cell.setCellValue(organ.getName());
            cell.setCellStyle(style);

            cell = row.createCell(2);
            cell.setCellValue(organ.getInCharge());
            cell.setCellStyle(style);

            cell = row.createCell(3);
            cell.setCellValue(organ.getDomain());
            cell.setCellStyle(style);

            cell = row.createCell(4);
            cell.setCellValue(organ.getEmail());
            cell.setCellStyle(style);

            cell = row.createCell(5);
            cell.setCellValue(organ.getAddress());
            cell.setCellStyle(style);

            cell = row.createCell(6);
            cell.setCellValue(organ.getTelephone());
            cell.setCellStyle(style);

            cell = row.createCell(7);
            cell.setCellValue(organ.getFax());
            cell.setCellStyle(style);

            cell = row.createCell(8);
            cell.setCellValue(organ.getWebsite());
            cell.setCellStyle(style);

            cell = row.createCell(9);
            cell.setCellValue(organ.getToken());
            cell.setCellStyle(style);
            numRow++;
        }
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
        ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "POST");
        activityLogRepository.save(activityLogSave);
        logger.info("Write organs to Excel END!!!!!!!!!");
    }

    @Override
    public void templateExcel(HttpServletResponse response) throws IOException {
        String content = "admim dynamic contact template excel";
        int type = 1;
        createOrganExcelHeader();
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);
        workbook.close();
        outputStream.close();
        ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "POST");
        activityLogRepository.save(activityLogSave);
        logger.info("Dowloaf Template Excel Success!!!!!!!!");
    }

    private void createOrganExcelHeader() {
        workbook = new XSSFWorkbook();

        sheet = workbook.createSheet(PathResources.File_excel_sheet_name_dynamic);
        sheet.setColumnWidth(0, 1500);
        sheet.setColumnWidth(1, 10000);
        sheet.setColumnWidth(2, 4000);
        sheet.setColumnWidth(3, 5000);
        sheet.setColumnWidth(4, 5000);
        sheet.setColumnWidth(5, 4000);
        sheet.setColumnWidth(6, 5000);
        sheet.setColumnWidth(7, 4000);
        sheet.setColumnWidth(8, 6000);
        sheet.setColumnWidth(9, 7000);
        sheet.setColumnWidth(10, 9000);
        sheet.setColumnWidth(11, 9000);
        sheet.setColumnWidth(12, 8000);

        sheet.setDefaultRowHeight((short) 450);

        Row header = sheet.createRow(0);

        createHeaderStyle();

        Cell headerCell;

        // Write header row to excel file for organization
        String[] columnNames = {"STT", "Tên tổ chức", "Phụ trách", "Mã định danh", "Mã định danh mới", "Thư điện tử", "Địa chỉ", "Số điện thoại", "Nội tỉnh (Boolean)", "Nhận cảnh báo (Boolean)", "Liên thông VPCP mã cũ (Boolean)", "Liên thông VPCP mã mới (Boolean)", "Email nhận thông báo"};
        for (int i = 0; i < columnNames.length; i++) {
            headerCell = header.createCell(i);
            headerCell.setCellValue(columnNames[i]);
            headerCell.setCellStyle(headerStyle);
        }
    }

    private void createHeaderStyle() {
        headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        font = ((XSSFWorkbook) workbook).createFont();
        font.setFontName("Times New Roman");
        font.setFontHeightInPoints((short) 14);
        font.setBold(true);
        headerStyle.setFont(font);
    }

    public ChartDataDto getChartData() {
        String content = "admin dynamic contact get chart data";
        int type = 1;

        List<String> labels = new ArrayList<>();
        labels.add("January");
        labels.add("February");
        labels.add("March");
        labels.add("April");
        labels.add("May");
        labels.add("June");
        labels.add("July");
        labels.add("August");
        labels.add("September");
        labels.add("Octember");
        labels.add("November");
        labels.add("December");


        DataSet registryDataset = DataSet.builder()
                .label("Đăng ký")
                .backgroundColor("#7FB3D5")
                .borderColor("#f85c64")
                .borderWidth(1)
                .hoverBackgroundColor("#5499C7")
                .hoverBorderColor("#5499C7")
                .build();

        List<Integer> regisData = new ArrayList<>();

        DataSet acceptDataset = DataSet.builder()
                .label("Chấp nhận")
                .backgroundColor("#89f4ac")
                .borderColor("#f85c64")
                .borderWidth(1)
                .hoverBackgroundColor("#57e085")
                .hoverBorderColor("#57e085")
                .build();

        List<Integer> acceptData = new ArrayList<>();

        DataSet rejectDataset = DataSet.builder()
                .label("Từ chối")
                .backgroundColor("#f85c64")
                .borderColor("#f85c64")
                .borderWidth(1)
                .hoverBackgroundColor("#f94f58")
                .hoverBorderColor("#f94f58")
                .build();


        List<Integer> rejectData = new ArrayList<>();


        for (int i = 1; i <= 12; i++) {

            int sum_regis = 0;
            int sum_accept = 0;
            int sum_reject = 0;
            List<DynamicContact> dynamicContacts = dynamicContactRepository.findByMonth(i);
            for (DynamicContact e : dynamicContacts) {
                if (e.getActive() == 1) {
                    sum_regis++;
                } else if (e.getActive() == 2) {
                    sum_accept++;
                } else {
                    sum_reject++;
                }
            }
            regisData.add(sum_regis);
            acceptData.add(sum_accept);
            rejectData.add(sum_reject);
        }
        registryDataset.setData(regisData);
        acceptDataset.setData(acceptData);
        rejectDataset.setData(rejectData);
        List<DataSet> datasets = new ArrayList<>();
        datasets.add(registryDataset);
        datasets.add(acceptDataset);
        datasets.add(rejectDataset);
        ChartDataDto dataObject = new ChartDataDto();
        dataObject.setLabels(labels);
        dataObject.setDataSets(datasets);

        ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "GET");
        activityLogRepository.save(activityLogSave);

        return dataObject;

    }

//    @Override
//    public ContactStatusDto getSumContactStatus(int month) {
//
//
//        return null;
//    }

    @Override
    public ResponseEntity<?> update(DynamicContactUpdateDto dynamicContactUpdateDto, String ip) {
        String content = "admin dynamic contact update";
        int type = 1;
        try {
            DynamicContact dynamicContact = dynamicContactRepository.getById(dynamicContactUpdateDto.getId());
            if (dynamicContact != null) {
                dynamicContact.setName(dynamicContactUpdateDto.getName());
                dynamicContact.setInCharge(dynamicContactUpdateDto.getInCharge());
                dynamicContact.setDomain(dynamicContactUpdateDto.getDomain());
                dynamicContact.setDomainNew(dynamicContactUpdateDto.getDomainNew());
                dynamicContact.setEmail(dynamicContactUpdateDto.getEmail());
                dynamicContact.setAddress(dynamicContactUpdateDto.getAddress());
                dynamicContact.setTelephone(dynamicContactUpdateDto.getTelephone());
                dynamicContact.setFax(dynamicContactUpdateDto.getFax());
                dynamicContact.setWebsite(dynamicContactUpdateDto.getWebsite());
                dynamicContact.setType(dynamicContactUpdateDto.getType());
                dynamicContact.setParent(dynamicContactUpdateDto.getParent());
                dynamicContact.setVersion(dynamicContactUpdateDto.getVersion());
                dynamicContact.setToken(dynamicContact.getToken());
                dynamicContact.setStatus(dynamicContactUpdateDto.isStatus());
                dynamicContact.setAgency(dynamicContactUpdateDto.isAgency());
                dynamicContact.setCreateDate(dynamicContact.getCreateDate());
                dynamicContact.setModifiedDate(new Date());
                dynamicContact.setReceiveNotify(dynamicContactUpdateDto.isReceiveNotify());
                dynamicContact.setSendToVPCP(dynamicContactUpdateDto.isSendToVPCP());
                dynamicContact.setIntegratorCenter(dynamicContactUpdateDto.isIntegratorCenter());
                dynamicContact.set_egov(dynamicContactUpdateDto.is_egov());
                dynamicContact.setContact_egov(dynamicContactUpdateDto.getContact_egov());
                dynamicContact.setBtn_sendmail(dynamicContactUpdateDto.isBtn_sendmail());
                dynamicContact.setSend_vpcp_new(dynamicContactUpdateDto.isSend_vpcp_new());
                dynamicContact.setEmail_received_notify(dynamicContactUpdateDto.getEmail_received_notify());
            }
            int checkSendVPCPOnChange = Boolean.compare(dynamicContact.isSendToVPCP(), dynamicContactUpdateDto.isSendToVPCP());
            int checkSendVPCPOnChange_domainNew = Boolean.compare(dynamicContact.isSend_vpcp_new(), dynamicContactUpdateDto.isSend_vpcp_new());

            if (checkSendVPCPOnChange_domainNew != 0) {
                dynamicContact.setSend_vpcp_new(dynamicContactUpdateDto.isSend_vpcp_new());
                if (!dynamicContactUpdateDto.getTelephone().equals(""))
                    dynamicContact.setTelephone(dynamicContactUpdateDto.getTelephone());
                dynamicContactRepository.save(dynamicContact);
                if (dynamicContactUpdateDto.isSend_vpcp_new() == false) {
                    String jsonHeader = "{\"AgencyCode\":\"" + dynamicContactUpdateDto.getDomain() + "\"}";
                    dynamicContact.setSend_vpcp_new(false);
                    dynamicContactRepository.save(dynamicContact);
                    logger.info("xoa dang ky ma moi thanh cong");
                }
            }
            if (checkSendVPCPOnChange != 0) {
                int flag_check_vpcp = 0;
                dynamicContact.setSendToVPCP(dynamicContactUpdateDto.isSendToVPCP());
                if (!dynamicContactUpdateDto.getTelephone().equals(""))
                    dynamicContact.setTelephone(dynamicContactUpdateDto.getTelephone());
                dynamicContactRepository.save(dynamicContact);
                if (dynamicContactUpdateDto.isSendToVPCP() == false) {
                    dynamicContact.setSend_vpcp_new(false);
                    dynamicContactRepository.save(dynamicContact);
                    logger.info("Xoa dv ma cu thanh cong");

                }
            }
            if (!dynamicContactUpdateDto.getTelephone().equals(""))
                dynamicContact.setTelephone(dynamicContactUpdateDto.getTelephone());
            dynamicContactRepository.save(dynamicContact);
            logger.info("update edynamic contact successful");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "Đăng ký liên thông VPCP mã mới : {0}"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, "Lỗi ngoại lệ: {0}", false, true));
        }
    }

    @Override
    public ResponseEntity<?> delete(Long id, String ip) {
        String content = "admin position delete";
        int type = 1;
        try {
            if (!dynamicContactRepository.existsById(id)) {
                logger.info("Dynamic contact not exits id: " + id);
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"Dynamic contact not exsits"));
            } else {
                dynamicContactRepository.deleteById(id);
                logger.info("delete success Dynamic contact id: " + id);
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> imExcelport(MultipartFile multipartfiles, String ip) {
        String content = "admin dynamic contact template excel";
        int type = 1;
        if (!multipartfiles.isEmpty()) {
            List<DynamicContactInsertDto> permissionExcelDtos = new ArrayList<>();
            try {
                XSSFWorkbook workbook = new XSSFWorkbook(multipartfiles.getInputStream());
                XSSFSheet sheet = workbook.getSheetAt(0);
                if (sheet == null || !sheet.getSheetName().equals(PathResources.File_excel_sheet_name_dynamic)) {
                    return ResponseEntity.ok(new MessageResponse(Status.NOT_EXITS, "Sheet không đúng định dạng", false, true));
                }
                for (int rowIndex = 0; rowIndex <= getNumberOfNonEmptyCells(sheet, 0) - 1; rowIndex++) {
                    XSSFRow row = sheet.getRow(rowIndex);
                    if (rowIndex == 0) {
                        int i =0 ;
                        while ( true ){
                            if (row == null || row.getCell(i) == null || row.getCell(i).getCellType() == CellType.BLANK) {
                                break;
                            }
                            if (String.valueOf(row.getCell(i)).toString() != null){
                                if(compareCell(String.valueOf(row.getCell(i)).toString() )== false  ){
                                    return ResponseEntity.ok(new MessageResponse(Status.NOT_EXITS, "Không tìm thấy cột  "+ String.valueOf(row.getCell(i)).toString() , false, true));
                                }
                            }
                            i++;
                        }
                        if (i < 13)
                        {
                            return ResponseEntity.ok(new MessageResponse(Status.NOT_EXITS, "Không đủ số lượng cột ", false, true));
                        }
                        continue;
                    }
                    try {
                        String name = String.valueOf(row.getCell(1).toString());
                        String inCharge = String.valueOf(row.getCell(2).toString());
                        String domain = String.valueOf(row.getCell(3).toString());
                        String domainNew = String.valueOf(row.getCell(4).toString());
                        String email = String.valueOf(row.getCell(5).toString());
                        String address = String.valueOf(row.getCell(6).toString());
                        String telephone = String.valueOf(row.getCell(7).toString());
                        boolean agency = "1.0".equals(row.getCell(8).toString());
                        boolean receiveNotify = "1.0".equals(row.getCell(9).toString());
                        boolean sendToVPCP = "1.0".equals(row.getCell(10).toString());
                        boolean send_Vpcp_New = "1.0".equals(row.getCell(11).toString());
                        String email_Received_Notify = String.valueOf(row.getCell(12).toString());
                        DynamicContactInsertDto permissionExcelDto = DynamicContactInsertDto.builder().name(name)
                                .inCharge(inCharge).domain(domain).domainNew(domainNew).email(email).address(address).telephone(telephone)
                                .agency(agency).receiveNotify(receiveNotify).sendToVPCP(sendToVPCP).send_vpcp_new(send_Vpcp_New).email_received_notify(email_Received_Notify).build();
                        permissionExcelDtos.add(permissionExcelDto);
                        System.out.println("dynamiec contact---------" + permissionExcelDtos);
                    }catch (Exception e){
                        return ResponseEntity.ok(new MessageResponse(Status.FAIL, "Cần điền đầy đủ thông tin đơn vị và đúng kiểu dữ liệu", false, true));
                    }


                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (!permissionExcelDtos.isEmpty()) {
                for (int i = 0; i < permissionExcelDtos.size(); i++) {
                    DynamicContactInsertDto permissionInsertDto = modelMapper.map(permissionExcelDtos.get(i), DynamicContactInsertDto.class);
                    ResponseEntity<?> response = this.insert(permissionInsertDto, ip);
                    logger.info("Insert success dynamic: " + permissionInsertDto.getDomain());
                    MessageResponse messageResponse = (MessageResponse) response.getBody();
                    if (messageResponse.getStatus() == Status.DUPLICATE) {
                        return ResponseEntity.ok(new MessageResponse(Status.DUPLICATE, "Mã định danh cũ hoặc mớ đã tồn tại", false, true));
                    }
                    if (messageResponse.getStatus() == Status.EXCEPTION) {
                        return ResponseEntity.ok(new MessageResponse(Status.EXCEPTION, "Lỗi ngoại lệ: {0}", false, true));                    }
                }
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESS"));
            }else {
                return ResponseEntity.ok(new MessageResponse(Status.NULL, "File trống", false, true));                    }
            }
        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception ssss"));
    }

    @Override
    public ResponseEntity<?> reject(IdDto dto, String ip) {
        String content = "admin dynamic contact reject";
        // thu hoi status == false
        // getList = active 1
        // cho phe duyet = actice 2
        // tu choi = active 3
        try {
            DynamicContact raw = dynamicContactRepository.findbyid(dto.getId());
            if (raw == null) {
                ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.NOT_EXITS, true, false));
            } else {
                raw.setStatus(false);
                raw.setModifiedDate(new Date());
                dynamicContactRepository.save(raw);
                logger.info("dynamicContact reject success: " + raw.getId());
                ActivityLog activityLogSave = new ActivityLog(1,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.REJECT_SUCCESS, true, false));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListCancel(int page, int size, String domain, String name, String ip) {
        String content = "admin dynamic contact get list cancel";
        int type = 1;
        try {
            List<DynamicContact> dynamicContacts = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            Page<DynamicContact> pageDynamicContact = dynamicContactRepository.findByDomainAndActiveAndName(name != null ? name.trim() : null, domain != null ? domain.trim() : null, paging);
            dynamicContacts = pageDynamicContact.getContent();
            logger.info("get list dynamic contact cancel success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(dynamicContacts, pageDynamicContact.getTotalElements(), pageDynamicContact.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    public boolean compareCell(String text ) {
        String[] columnNames = {"STT", "Tên tổ chức", "Phụ trách", "Mã định danh", "Mã định danh mới", "Thư điện tử", "Địa chỉ", "Số điện thoại", "Nội tỉnh (Boolean)", "Nhận cảnh báo (Boolean)", "Liên thông VPCP mã cũ (Boolean)", "Liên thông VPCP mã mới (Boolean)", "Email nhận thông báo"};
        for (int i = 0; i < columnNames.length; i++) {
            if (text.equals(columnNames[i])) {
                return true;
            }
        }
        return false;
    }
    public static int getNumberOfNonEmptyCells(XSSFSheet sheet, int columnIndex) {
        int numOfNonEmptyCells = 0;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            XSSFRow row = sheet.getRow(i);
            if (row != null) {
                XSSFCell cell = row.getCell(columnIndex);
                if (cell != null && cell.getCellType() != CellType.BLANK) {
                    numOfNonEmptyCells++;
                }
            }
        }
        return numOfNonEmptyCells;
    }
}
