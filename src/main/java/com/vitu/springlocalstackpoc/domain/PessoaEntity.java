package com.vitu.springlocalstackpoc.domain;

import com.vitu.springlocalstackpoc.annotations.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbBean
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(name = "pessoa")
public class PessoaEntity {

    private String pessoaId;
    private String nome;
    private String email;
    private String telefone;

    @DynamoDbPartitionKey
    public String getPessoaId() {
        return pessoaId;
    }
}
