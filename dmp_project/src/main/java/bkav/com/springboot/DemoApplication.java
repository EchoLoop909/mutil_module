////package bkav.com.springboot;
////
////
////import com.example.multimodule.service.MyService;
////import org.springframework.boot.SpringApplication;
////import org.springframework.boot.autoconfigure.SpringBootApplication;
////import org.springframework.web.bind.annotation.GetMapping;
////import org.springframework.web.bind.annotation.RestController;
////
////@SpringBootApplication(scanBasePackages = "com.example.multimodule")
////@RestController
////public class DemoApplication {
////
////    private final MyService myService;
////
////    public DemoApplication(MyService myService) {
////        this.myService = myService;
////    }
////
////    @GetMapping("/")
////    public String home() {
////        return myService.message();
////    }
////
////    public static void main(String[] args) {
////        SpringApplication.run(DemoApplication.class, args);
////    }
////}
//
//package bkav.com.springboot;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//@SpringBootApplication(scanBasePackages = {"bkav.com.springboot", "com.example.multimodule"})
//public class DemoApplication {
//
//    public static void main(String[] args) {
//        SpringApplication.run(DemoApplication.class, args);
//    }
//}
