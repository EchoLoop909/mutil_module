package bkav.com.springboot.payload.util.Dynamic;

import com.google.common.base.Strings;
import org.apache.log4j.Logger;


import javax.lang.model.element.Element;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class DateUtils {
    private static final Logger LOG = Logger.getLogger(DateUtils.class);
    public static final String VN_DATE_FORMAT = "dd/MM/yyyy";
    public static final String DEFAULT_DATE_FORMAT = "yyyy/MM/dd";

    public static final String DEFAULT_DATETIME_FORMAT = "yyyy/MM/dd HH:mm:ss";
    public static final String VN_DATETIME_FORMAT_NEW = "dd/MM/yyyy HH:mm:ss";
    public static final String DEFAULT_DATE_FORMAT_REVERSE = "dd/MM/yyyy";
    public static final String DATE_FORMAT_NEW = "yyyy-MM-dd";

    public static final String VN_DATETIME_FORMAT_D = "dd-MM-yyyy HH:mm:ss";

    public static final String VN_DATE_FORMAT_D = "dd_MM_yyyy";
    public static final String REGEX_VN_DATE_FORMAT = "^\\d{2}/\\d{2}/\\d{4}$";

    public static final String REGEX_DEFAULT_DATE_FORMAT = "^\\d{4}/\\d{2}/\\d{2}$";

    public static final String REGEX_DEFAULT_DATETIME_FORMAT = "^\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}$";
    public static final String REGEX_VN_DATETIME_FORMAT_NEW = "^\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}$";




    public DateUtils() {
    }


    public static boolean checkRegex( String value ,String regexValue   ){
        Pattern pattern = Pattern.compile(regexValue);

        // Tạo Matcher từ chuỗi kiểm tra và Pattern
        Matcher matcher = pattern.matcher(value);

        // Kiểm tra xem chuỗi có khớp với biểu thức chính quy hay không
        if (matcher.matches()) {
            return  true;
        } else {
            return false;
        }

    }

    public static Date parse(String dateStrValue , String format ) {
        try {
            if(DateUtils.checkRegex(dateStrValue,REGEX_DEFAULT_DATE_FORMAT)){
                System.out.printf("1");
                return new SimpleDateFormat(DateUtils.DEFAULT_DATE_FORMAT).parse(dateStrValue);
            } else if(DateUtils.checkRegex(dateStrValue,REGEX_VN_DATE_FORMAT)){
                System.out.printf("2");
                return new SimpleDateFormat(DateUtils.VN_DATE_FORMAT).parse(dateStrValue);
            }
            else if(DateUtils.checkRegex(dateStrValue,REGEX_DEFAULT_DATETIME_FORMAT)){
                System.out.printf("3");
                return new SimpleDateFormat(DateUtils.DEFAULT_DATETIME_FORMAT).parse(dateStrValue);
            }
            else if(DateUtils.checkRegex(dateStrValue,REGEX_VN_DATETIME_FORMAT_NEW)){
                System.out.printf("4");
                return new SimpleDateFormat(DateUtils.VN_DATETIME_FORMAT_NEW).parse(dateStrValue);
            }
            else {
                System.out.printf("5");
                return new SimpleDateFormat(DateUtils.DEFAULT_DATE_FORMAT).parse(dateStrValue);
            }

        } catch (Exception e) {
            LOG.warn("Could not parse [{" + dateStrValue + "}] to date with given format [{" + DateUtils.DEFAULT_DATE_FORMAT + "}] to date", e);
            return  null;
        }

    }





    public static String format(Date paramDate, String format) {
        if (paramDate == null) {
            return null;
        } else {
            if (Strings.isNullOrEmpty(format)) {
                format = DEFAULT_DATE_FORMAT;
            }

            SimpleDateFormat localSimpleDateFormat = new SimpleDateFormat(format);
            return localSimpleDateFormat.format(paramDate);
        }
    }

    public static String format(Date date) {
        return format(date, DEFAULT_DATE_FORMAT);
    }

}
