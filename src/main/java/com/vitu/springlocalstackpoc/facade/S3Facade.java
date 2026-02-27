package com.vitu.springlocalstackpoc.facade;

import com.vitu.springlocalstackpoc.domain.Pessoa;
import io.awspring.cloud.s3.S3Resource;
import io.awspring.cloud.s3.S3Template;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.*;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class S3Facade {

    private final static String BUCKET_NAME = "my-bucket";

    private final S3Client s3Client;
    private final S3Template s3Template;

    S3Facade(S3Client  s3Client, S3Template s3Template) {
        this.s3Client = s3Client;
        this.s3Template = s3Template;
    }

    public void lerArquivo(String bucket, String nomeArquivo) throws IOException {
        ResponseInputStream<GetObjectResponse> response = s3Client.getObject(
                request -> request.bucket(bucket).key(nomeArquivo));

        String fileContent = StreamUtils.copyToString(response, StandardCharsets.UTF_8);

        log.info("Dados: {}",fileContent);
    }

    public void verificaSeBucketExiste(String bucket) {
        boolean bucketExists = s3Template.bucketExists(bucket);
        log.info("Bucket {} exists: {}",bucket, bucketExists);
    }

    public void salvarObjetoJava() {
        Pessoa pessoa = new Pessoa("Oberon", "oberon@gmail.com", "82987654321");
        S3Resource store = s3Template.store(BUCKET_NAME, "teste.json", pessoa);
        log.info("pessoa salva no s3: {}", store);
    }

    public void salvarArquivo() throws FileNotFoundException {

        InputStream arquivo = new FileInputStream("src/main/resources/static/nomes.txt");
        S3Resource store = s3Template.upload("arquivo-bucket", "nomes.txt", arquivo);

        log.info("arquivo salvo no s3: {}", store);
    }

}
