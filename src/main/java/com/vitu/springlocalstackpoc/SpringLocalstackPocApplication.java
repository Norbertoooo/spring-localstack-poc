package com.vitu.springlocalstackpoc;

import com.vitu.springlocalstackpoc.facade.S3Facade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@Slf4j
@EnableScheduling
@SpringBootApplication
public class SpringLocalstackPocApplication implements CommandLineRunner {

    @Autowired
    private S3Facade s3Facade;

    public static void main(String[] args) {
        SpringApplication.run(SpringLocalstackPocApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            s3Facade.verificaSeBucketExiste("my-bucket");
            s3Facade.verificaSeBucketExiste("arquivo-bucket");
            s3Facade.salvarObjetoJava();
            s3Facade.salvarArquivo();
            s3Facade.lerArquivo("my-bucket", "teste.json");
            s3Facade.lerArquivo("arquivo-bucket", "nomes.txt");
        } catch (Exception e) {
            log.error(e.getLocalizedMessage(), e);
        }
    }
}
