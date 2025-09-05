package bkav.com.springboot.payload.util;

import org.apache.commons.codec.binary.Base64;
//import org.apache.log4j.Logger;
import org.springframework.util.StringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

public abstract class Utilss {
    private static List<String> operators = Arrays.asList("gt", "gte", "lt", "lte");
    public static boolean isEmpty(String s) {
        return StringUtils.isEmpty(s);
    }

    public static boolean isRangeCondition(String operator) {
        return operators.contains(operator.toLowerCase());
    }

    public static String toYYYYMMDD(Date date) {
        if (date != null) {
            return new SimpleDateFormat("yyyy-MM-dd").format(date);
        }
        return null;
    }

    public static String toVNDAIndex(String yyyyMMdd) {
        return "userevent-" + yyyyMMdd.replace("-", ".");
    }

    public static String toYYYYMMDD_HHMM(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm").format(date);
    }

    public static String getHHmmTime(Date date) {
        return new SimpleDateFormat("HH:mm").format(date);
    }

    public static Date YYYYMMDDToDate(String yyyyMMdd) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMMdd);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String toSqlDateInString(Date date) {
        return new SimpleDateFormat("dd-MMM-yy").format(date);
    }

    public static String getSqlDate(int addMonth) {
        Calendar now = Calendar.getInstance();
        now.add(Calendar.MONTH, addMonth);
        return Utilss.toSqlDateInString(now.getTime());
    }

    public static Date toDateInString (String strDate) throws ParseException {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);

        return formatter.parse(strDate);
    }

    public static LocalDateTime toLocalDateTimeInString (String strLocalDate) { return LocalDateTime.parse(strLocalDate); }

    public static Date toDateInLocalDate (LocalDateTime localDateTime) { return java.sql.Timestamp.valueOf(localDateTime); }

    public static String getOrBlank(String input) {
        return input != null ? input : "";
    }

    public static Double getOrNull(String input) {
        return input != null ? Double.valueOf(input) : null;
    }

    public static String current_yyyyMMdd_Date() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        return sdf.format(new Date());
    }
    private static final String ALGORITHM = "HmacSHA1";
    public static String getRandomNumber(String organDomain, String organName) {
        try {
            String secretKey = UUID.randomUUID().toString();
            String baseString = organDomain + "/" + organName;
            SecretKeySpec key = new SecretKeySpec(secretKey.getBytes(StandardCharsets.UTF_8), ALGORITHM);
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(key);
            byte[] rawHmac = mac.doFinal(baseString.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(rawHmac);
        } catch (Exception e) {
            System.out.println("Error when gen key for organization register");
        }
        return "nodata";
    }
}
