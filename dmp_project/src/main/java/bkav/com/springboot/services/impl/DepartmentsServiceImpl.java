package bkav.com.springboot.services.impl;


import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Departments;
import bkav.com.springboot.models.Entities.EdocDynamicContact;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.services.DepartmentsService;
import bkav.com.springboot.tenant.TenantContextHolder;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DepartmentsServiceImpl implements DepartmentsService    {
    private static final Logger logger = LoggerFactory.getLogger(DepartmentsService.class);

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private EdocDynamicRepository edocDynamicRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private DepartsmentRepository departsmentRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TenantRepository tenantRepository;

    @EnableTenantFilter
    @Override
    public Object getList(String name, Boolean status, String unit, int pageIdx, int pageSize, String ip) {
        String content = "admin department get list";
        int type = 1;
        try {
            List<Departments> departments = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Departments> pageTest;

            if ((name == null || name.equals("")) && (unit != null && !unit.equals(""))){
                pageTest = departsmentRepository.findAllCus(Long.parseLong(unit), TenantContextHolder.getTenantId(),status, paging);
                departments = pageTest.getContent();
            }
            if ((name == null || name.equals("")) && (unit == null || unit.equals("")))
            {
                pageTest = departsmentRepository.findAllBySatus(status, paging,TenantContextHolder.getTenantId());
                departments = pageTest.getContent();
            }
            else{
                List<Departments> results =  new ArrayList<>();
                pageTest = departsmentRepository.search(Long.parseLong(unit), status, name, paging, TenantContextHolder.getTenantId());
                departments = pageTest.getContent();
                //add list searched to results
                for (int i = 0; i < departments.size(); i++) {
                    results.add(departments.get(i));
                }

                Set<Long> lv2 = new HashSet<>();
                List<Departments> parentlv2 =  new ArrayList<>();
                for (int i = 0; i < departments.size(); i++) {
                    lv2.add(departments.get(i).getParent_Id());
                }
                for (Long id : lv2) {
                    try {
                        Departments parent = departsmentRepository.findDepartmentById(id);
                        parentlv2.add(parent);
                    }catch (Exception e){
                        logger.info(String.valueOf(e));
                        logger.error("Ko tim thay department parent: " + id);
                    }
                }
                Set<Long> lv3 = new HashSet<>();
                List<Departments> parentlv3=  new ArrayList<>();
                for (int i = 0; i < parentlv2.size(); i++) {
                    lv3.add(parentlv2.get(i).getParent_Id());
                }
                for (Long id : lv3) {
                    try {
                        Departments parent = departsmentRepository.findDepartmentById(id);
                        parentlv3.add(parent);
                    }catch (Exception e){
                        logger.info(String.valueOf(e));
                        logger.error("Ko tim thay department parent: " + id);
                    }
                }
                Set<Long> lv4 = new HashSet<>();
                List<Departments> parentlv4=  new ArrayList<>();
                for (int i = 0; i < parentlv3.size(); i++) {
                    lv4.add(parentlv3.get(i).getParent_Id());
                }
                for (Long id : lv4) {
                    try {
                        Departments parent = departsmentRepository.findDepartmentById(id);
                        parentlv4.add(parent);
                    }catch (Exception e){
                        logger.info(String.valueOf(e));
                        logger.error("Ko tim thay department parent: " + id);
                    }
                }
                Set<Departments> set = new HashSet<>(results);
                set.addAll(parentlv2);
                set.addAll(parentlv3);
                set.addAll(parentlv4);
                List<Departments> mergedList = new ArrayList<>(set);
                logger.info("get list Department success page: " + pageIdx + " size: " + pageSize);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponses(mergedList, mergedList.size(), pageTest.getTotalPages(), HttpStatus.OK);
            }
            logger.info("get list Department success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(departments, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }

    }

    @Override
    public Object getListByUserId(Long userId, int pageIdx, int pageSize, String ip) {
        String content = "admin department get list by user";
        int type = 1;
        try {
            List<Departments> departments = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Departments> pageTest;
            pageTest = departsmentRepository.findDepartmentByUserId(userId,TenantContextHolder.getTenantId() ,paging);
            departments = pageTest.getContent();
            logger.info("get list Department by UserID success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(departments, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert(DeptInsertDto department, String ip) {
        String content = "admin department insert";
        int type = 1;
        try {
            // check trùng dept path
            if ((departsmentRepository.countDeptmentExits(department.getDepartmentPath().trim(), TenantContextHolder.getTenantId())) > 0) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "Department exited"));
            }
            int code = (int) Math.floor(((Math.random() * 899999) + 100000));
            String deptName = "";
            String departmentextid = "";
            Long parent_id;
            Boolean status;
            String level;
            String stringArray = department.getDepartmentPath().trim();
            int index = 0;
            for (int i = 0; i < stringArray.length(); i++) {
                char ch = stringArray.charAt(i);
                System.out.println(ch);
                if (ch == '/') {
                    index++;
                }
                System.out.println(ch);

            }
            System.out.println("index: " + index);
            if (index < 1 || index > 3) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
            }
            String arrayPath[] = stringArray.split("/");
            if (arrayPath.length <= 1 || stringArray == null) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
            }
            String searchByDeptPath = department.getDepartmentPath().substring(0, (department.getDepartmentPath().trim().length() - (arrayPath[arrayPath.length - 1].length())) - 1);
            System.out.println("search by dept path : " + searchByDeptPath);
            if (departsmentRepository.existsByCode(department.getCode())) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Code already exsits"));
            }
            if (arrayPath.length == 2) {
                Departments departments = departsmentRepository.findByDepartmentPath(searchByDeptPath.trim()).get();

//                System.out.println(departments.getDepartmenTextId());
                level = "2";
                department.setLevel(level);
                deptName = arrayPath[1];

                char firstCharactor = deptName.charAt(0);

                if (!((firstCharactor > 64 && firstCharactor < 91) || (firstCharactor > 96 && firstCharactor < 123))) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "The first character must be the letters of the alphabet"));
                }
                if ((firstCharactor > 96 && firstCharactor < 123)) {
                    firstCharactor = (char) (firstCharactor - 32);
                    String upperFirstLester = String.valueOf(firstCharactor);
                    String subdeptName = deptName.substring(1, deptName.length());
                    deptName = upperFirstLester + subdeptName;
                }

                parent_id = departments.getId();
                status = true;
                departmentextid = department.getDepartmenTextId();
                String domain = departments.getDomain();
                String subDomain[] = domain.split("[.]");
                subDomain[2] = String.valueOf((int) Math.floor(((Math.random() * 89) + 10)));
                domain = "000.00" + "." + subDomain[2] + "." + subDomain[3];
                System.out.println(domain);
                String deptPath = department.getDepartmentPath();
                String deptPathArr[] = deptPath.split("/");
                deptPath = deptPathArr[0] + "/" + deptName;
                department.setDepartmentPath(deptPath);
                department.setCode(String.valueOf(code));
                department.setDomain(domain);
                department.setName(deptName);
                department.setParent_Id(parent_id);
                department.setDepartmenTextId(departmentextid);
                String[] words = deptName.split("\\s+");
                String short_name = ""; // Khởi tạo short_name trước khi sử dụng
                for (String word : words) {
                    if (!word.isEmpty()) {
                        char firstLetter = word.charAt(0);
                        short_name += firstLetter;
                    }
                }
                department.setShortName(short_name);
                department.setStatus(status);
                department.setLevel(level);
                Departments d = converDtoToEntity(department);
                d.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                d.setShortName(short_name);
                d.setCreateBy("admin");
                d.setCreate_Time(new Date());
                Departments updateDept = new Departments();
                departsmentRepository.save(d);
                updateDept = departsmentRepository.findByDepartmentPath(d.getDepartmentPath()).get();

                String deptmenttextIdupdate = departments.getDepartmenTextId() + "." + updateDept.getId();
                updateDept.setDepartmenTextId(deptmenttextIdupdate);
                updateDept.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                departsmentRepository.save(updateDept);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
            }
            if (arrayPath.length == 3) {
                Departments departments = departsmentRepository.findByDepartmentPath(searchByDeptPath).get();

                System.out.println(departments.getDepartmenTextId());
                level = "3";
                department.setLevel(level);
                deptName = arrayPath[2];
                char firstCharactor = deptName.charAt(0);

                if (!((firstCharactor > 64 && firstCharactor < 91) || (firstCharactor > 96 && firstCharactor < 123))) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "The first character must be the letters of the alphabet"));
                }
                if ((firstCharactor > 96 && firstCharactor < 123)) {
                    firstCharactor = (char) (firstCharactor - 32);
                    String upperFirstLester = String.valueOf(firstCharactor);
                    String subdeptName = deptName.substring(1, deptName.length());
                    deptName = upperFirstLester + subdeptName;
                }
                parent_id = departments.getId();
                status = true;
                departmentextid = department.getDepartmenTextId();
                String domain = departments.getDomain();

                String subDomain[] = domain.split("[.]");

                subDomain[1] = String.valueOf((int) Math.floor(((Math.random() * 89) + 10)));

                domain = "000." + subDomain[1] + "." + subDomain[2] + "." + subDomain[3];

                System.out.println(domain);
                String deptPath = department.getDepartmentPath();

                String deptPathArr[] = deptPath.split("/");

                deptPath = deptPathArr[0] + "/" + deptPathArr[1] + "/" + deptName;

                department.setDepartmentPath(deptPath);

                department.setCode(String.valueOf(code));
                department.setDomain(domain);
                department.setName(deptName);
                department.setParent_Id(parent_id);
                department.setDepartmenTextId(departmentextid);
                String[] words = deptName.split("\\s+");
                String short_name = "";
                for (String word : words) {
                    if (!word.isEmpty()) {
                        char firstLetter = word.charAt(0);
                        short_name += firstLetter;
                    }
                }
                department.setShortName(short_name);
                department.setStatus(status);
                department.setLevel(level);
                Departments d = converDtoToEntity(department);
                d.setShortName(short_name);
                d.setCreateBy("admin");
                d.setCreate_Time(new Date());
                d.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                Departments updateDept = new Departments();
                departsmentRepository.save(d);
                updateDept = departsmentRepository.findByDepartmentPath(d.getDepartmentPath()).get();

                String deptmenttextIdupdate = departments.getDepartmenTextId() + "." + updateDept.getId();
                updateDept.setDepartmenTextId(deptmenttextIdupdate);
                updateDept.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                departsmentRepository.save(updateDept);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
            }
            if (arrayPath.length == 4) {
                Departments departments = departsmentRepository.findByDepartmentPath(searchByDeptPath).get();

                System.out.println(departments.getDepartmenTextId());
                level = "4";
                department.setLevel(level);
                deptName = arrayPath[3];
                char firstCharactor = deptName.charAt(0);

                if (!((firstCharactor > 64 && firstCharactor < 91) || (firstCharactor > 96 && firstCharactor < 123))) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "The first character must be the letters of the alphabet"));
                }
                if ((firstCharactor > 96 && firstCharactor < 123)) {
                    firstCharactor = (char) (firstCharactor - 32);
                    String upperFirstLester = String.valueOf(firstCharactor);
                    String subdeptName = deptName.substring(1, deptName.length());
                    deptName = upperFirstLester + subdeptName;
                }
                parent_id = departments.getId();
                status = true;
                departmentextid = department.getDepartmenTextId();
                String domain = departments.getDomain();

                String subDomain[] = domain.split("[.]");

                subDomain[0] = String.valueOf((int) Math.floor(((Math.random() * 89) + 100)));

                domain = subDomain[0] + "." + subDomain[1] + "." + subDomain[2] + "." + subDomain[3];

                System.out.println(domain);

                String deptPath = department.getDepartmentPath();

                String deptPathArr[] = deptPath.split("/");

                deptPath = deptPathArr[0] + "/" + deptPathArr[1] + "/" + deptPathArr[2] + "/" + deptName;

                department.setDepartmentPath(deptPath);

                department.setCode(String.valueOf(code));
                department.setDomain(domain);
                department.setName(deptName);
                department.setParent_Id(parent_id);
                department.setDepartmenTextId(departmentextid);
                String[] words = deptName.split("\\s+");
                String short_name = "";
                for (String word : words) {
                    if (!word.isEmpty()) {
                        char firstLetter = word.charAt(0);
                        short_name += firstLetter;
                    }
                }
                department.setShortName(short_name);
                department.setStatus(status);
                department.setLevel(level);
                Departments d = converDtoToEntity(department);
                d.setShortName(short_name);
                d.setCreateBy("admin");
                d.setCreate_Time(new Date());
                d.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                Departments updateDept = new Departments();
                departsmentRepository.save(d);
                updateDept = departsmentRepository.findByDepartmentPath(d.getDepartmentPath()).get();

                String deptmenttextIdupdate = departments.getDepartmenTextId() + "." + updateDept.getId();
                updateDept.setDepartmenTextId(deptmenttextIdupdate);
                updateDept.setTenant(tenantRepository.getById(TenantContextHolder.getTenantId()));
                System.out.println(updateDept.getShortName() + "updateDept");
                departsmentRepository.save(updateDept);
            }
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            logger.info(String.valueOf(e));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }


    @Override
    public List<Departments> getAllDepartments() {
        return departsmentRepository.findAll();
    }

    @Override
    public ResponseEntity<?> insertUser(DeptUserInsertDto dto, String ip) {
        String content = "admin department insert user in department";
        int type = 1;
        try {
            // 1 user in 1 dept 1 posititon 1 jobtitle
            try {
                for (int i = 0; i < dto.getUserIds().size(); i++) {
                    try {
                        departsmentRepository.deleteRelationShipByUserAnDept(dto.getUserIds().get(i), dto.getDeptId());
                    }catch (Exception e){
                        logger.info("new: " +  dto.getUserIds().get(i) + "--" + dto.getDeptId());
                    }
                    try {
                        departsmentRepository.insertUserToUD(dto.getUserIds().get(i),dto.getDeptId());
                    }catch (Exception E){
                        logger.info("error: " + dto.getDeptId() + "---" + dto.getUserIds().get(i));
                    }
                    try {
                        departsmentRepository.insertUserToDept(dto.getDeptId(), dto.getPosititonId(), dto.getUserIds().get(i), true, dto.getJobtitleId());
                    }catch (Exception e){
                        logger.info("error full: " + dto.getDeptId() + "---" + dto.getUserIds().get(i));
                    }
                }
            }catch (Exception e){
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                logger.info("insert false activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.FAILED_DEPENDENCY, new ResponseMess(0, "Some id not exsited"));
            }

            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    public Departments converDtoToEntity(DeptInsertDto deptInsertDto) {
        Departments departments = new Departments();
        departments.setCode(deptInsertDto.getCode());
        departments.setDomain(deptInsertDto.getDomain());
        departments.setName(deptInsertDto.getName());
        departments.setParent_Id(deptInsertDto.getParent_Id());
        departments.setDepartmenTextId(deptInsertDto.getDepartmenTextId());
        departments.setDepartmentPath(deptInsertDto.getDepartmentPath());
        departments.setStatus(deptInsertDto.getStatus());
        departments.setLevel(deptInsertDto.getLevel());
        return departments;
    }

    public String uppercaseFirstLeter(String input){
        char firstCharactor = input.charAt(0);
        if ((firstCharactor > 96 && firstCharactor < 123)) {
            firstCharactor = (char) (firstCharactor - 32);
            String upperFirstLester = String.valueOf(firstCharactor);
            String subInput = input.substring(1, input.length());
            input = upperFirstLester + subInput;
        }
        return input;
    }

    @Transactional
    @Override
    public ResponseEntity<?> update(DeptUpdateDto department, String ip) {
        String content = "admin department update";
        int type = 1;

        try {
            // Kiểm tra đầu vào
            if (department.getId() == null || department.getDepartmentPath() == null || department.getDepartmentPath().isEmpty()) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(50, "Department ID hoặc path không hợp lệ"));
            }

            Optional<Departments> optionalDepartments = departsmentRepository.findById(department.getId());
            if (!optionalDepartments.isPresent()) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(50, "Department ID không tồn tại"));
            }

            Departments departments = optionalDepartments.get();

            // Kiểm tra path
            String deptFullPath = department.getDepartmentPath();
            int slashCount = (int) deptFullPath.chars().filter(ch -> ch == '/').count();
            if (slashCount < 1 || slashCount > 3) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "department path không hợp lệ"));
            }

            String[] levelDept = deptFullPath.split("/");
            String[] deptOriginLevel = departments.getDepartmentPath().split("/");

            if (levelDept.length < deptOriginLevel.length - 2) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "department path không hợp lệ"));
            }

            for (int i = 0; i < deptOriginLevel.length - 2; i++) {
                if (!deptOriginLevel[i].equals(levelDept[i])) {
                    activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "department path không khớp với cấp cha"));
                }
            }

            // Cập nhật dữ liệu
            String newPath = uppercaseFirstLeter(deptFullPath);
            String lastLevelName = uppercaseFirstLeter(levelDept[levelDept.length - 1]);
            String shortName = Arrays.stream(lastLevelName.split("\\s+"))
                    .filter(w -> !w.isEmpty())
                    .map(w -> String.valueOf(w.charAt(0)))
                    .collect(Collectors.joining());

            departments.setDepartmentPath(newPath);
            departments.setName(lastLevelName);
            departments.setShortName(shortName);
            departments.setUpdateBy("admin");
            departments.setModify_Time(new Date());

            // Lưu DB
            departsmentRepository.save(departments);

            // Log hoạt động
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            logger.error("Lỗi khi update phòng ban: ", e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Lỗi hệ thống"));
        }
    }


    @Override
    @Transactional
    public ResponseEntity<?> updateUserInDept(UserInDeptUpdateDto dto, String ip) {
        String content = "admin department update user in department";
        int type = 1;
        try {
            departsmentRepository.deleteRelationShipByUserAnDept(dto.getUserId(), dto.getDeptId());
            logger.info("Delete by user and dept success");
            departsmentRepository.insertUserToDept(dto.getDeptId(), dto.getPositionId(), dto.getUserId(), true, dto.getJobtitleId());
            logger.info("Update success");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin department delete";
        int type = 1;
        try {
            if (!departsmentRepository.existsById(Long.valueOf(deleteDto.getId()))) {
                logger.info("department not exits id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                logger.info("delete success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "DpartmentId not exsits"));
            } else {
                departsmentRepository.deleteById(Long.valueOf(deleteDto.getId()));
                logger.info("delete success deparment id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                logger.info("delete success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> deleteUserInDept(UserInDeptDto dto, String ip) {
        String content = "admin department delete user in department";
        int type = 1;
        try {
            int count = departsmentRepository.count(dto.getDeptId(), TenantContextHolder.getTenantId());
            if (count > 0) {
                if (userRepository.existsById(dto.getUserId())) {
                    departsmentRepository.deleteCommonTableUD(dto.getDeptId(), dto.getUserId());
                    departsmentRepository.deleteRelationShipByUserAnDept(dto.getUserId(), dto.getDeptId());
                    logger.info("Delete succes userId: " + dto.getUserId() + " vs Department Id: " + dto.getDeptId());
                } else {
                    logger.info("Delete succes userId: " + dto.getUserId() + " vs Department Id: " + dto.getDeptId() + "fail");
                }
            } else {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_EXTENDED, new ResponseMess(0, "Department ID Not Exsited"));
            }
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @EnableTenantFilter
    @Override
    public Page<Departments> getDepartmentsByTenantId( Pageable pageable) {
        return departsmentRepository.findByTenant_TenantId(TenantContextHolder.getTenantId(),pageable);
    }
}
