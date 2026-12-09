package rwh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import rwh.dao.*;
import rwh.service.TankService;
import rwh.service.ReportService;
import rwh.util.DBConnection;

@SpringBootApplication
public class WebApplication {

    public static void main(String[] args) {

        DBConnection.init();

        SpringApplication.run(WebApplication.class, args);
    }

    @Bean
    public TankService tankService() {

        return new TankService(
                new TankDAO(),
                new RainfallDAO(),
                new UsageDAO(),
                new HarvestLogDAO()
        );
    }

    @Bean
    public ReportService reportService() {

        return new ReportService(new ReportDAO());
    }
}