package com.gdgp.metric.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gdgp.metric.entity.DataTableDef;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DataTableDefMapper extends BaseMapper<DataTableDef> {

    /**
     * 同步表结构
     * TODO: Implement schema synchronization
     */
    boolean syncSchema(String tableCode);
}
