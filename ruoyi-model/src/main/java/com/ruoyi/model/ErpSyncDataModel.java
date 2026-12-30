package com.ruoyi.model;

import com.ruoyi.model.domain.ErpSyncData;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description:
 * @author: genlin.Li
 * @create: 2023-04-27 14:47
 **/

@Data
@NoArgsConstructor
@ToString
@Accessors(chain = true)
@EqualsAndHashCode
public class ErpSyncDataModel extends ErpSyncData implements Serializable {

    private String apiUrl;

    private String apiKey;

}
