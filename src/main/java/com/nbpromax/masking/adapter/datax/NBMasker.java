package com.nbpromax.masking.adapter.datax;

import com.alibaba.datax.common.element.Column;
import com.alibaba.datax.common.element.Record;
import com.alibaba.datax.common.element.StringColumn;
import com.alibaba.datax.transformer.Transformer;
import com.nbpromax.masking.contract.Masker;
import com.nbpromax.masking.factory.MaskerFactory;

public class NBMasker extends Transformer {

    private static final MaskerFactory factory = MaskerFactory.getInstance();

    public NBMasker() {
        super.setTransformerName("mask");
    }

    @Override
    public Record evaluate(Record record, Object... params) {

        int columnIndex = (Integer) params[0];
        String maskType = params[1].toString();
        String maskConfig = params.length >= 3 ? params[2].toString() : "{}";

        Column column = record.getColumn(columnIndex);
        if (column == null || column.getRawData() == null) {
            return record;
        }

        Masker masker = factory.getMasker(maskType, maskConfig);

        String masked = masker.mask(column.asString());
        record.setColumn(columnIndex, new StringColumn(masked));
        return record;
    }
}

