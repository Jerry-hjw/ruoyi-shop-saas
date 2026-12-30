package com.ruoyi.kuaidi100;

import lombok.*;

import java.io.Serializable;

/**
 * 快递100接口
 *
 * @author ruoyi
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class KuaidiApiConfig implements Serializable {
    private static final long serialVersionUID = 8365822256469245771L;

    private String key;
    private String customer;
}
