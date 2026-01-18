package com.nbpromax.masking.core;

import com.nbpromax.masking.config.Configuration;
import com.nbpromax.masking.provider.DataProvider;
import com.nbpromax.masking.provider.impl.ListDataProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * 基于 List 数据的脱敏器抽象类，适用于单列表数据 JSON 资源。
 * JSON 文件示例：
 * {
 * "domains": ["qq.com", "163.com", "gmail.com"]
 * }
 */
public abstract class ListDataMasker extends BaseDataMasker<String> {

    protected ListDataMasker(Configuration configuration, String resourceFileName) {
        super(configuration, resourceFileName);
    }


    /**
     * 子类实现：指定如何把 String 元素转换为脱敏字符串
     */
    @Override
    protected String mapItemToString(String item) {
        return item;
    }

    /**
     * 统一创建 ListDataProvider
     */
    protected DataProvider<String> createProvider(String resourcePath) {
        List<String> allItems = new ArrayList<>();
        for (String key : keys()) {
            allItems.addAll(loadListFromResource(resourcePath, key));
        }
        return new ListDataProvider<>(allItems);
    }
}
