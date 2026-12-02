package com.mexel.frmk.db.mapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class CountTotalValueMapper extends DbMapper<BigDecimal[]> {

	@Override
	protected Collection<BigDecimal[]> doMap(ResultSet rs) throws SQLException{
		List<BigDecimal[]> lst = new ArrayList<BigDecimal[]>();
		while (rs.next()) {
			List<BigDecimal> val = new ArrayList<BigDecimal>();
			for(int i=0;i<rs.getMetaData().getColumnCount();i++) {
				val.add(rs.getBigDecimal(i+1));
			}
			lst.add(val.toArray(new BigDecimal[val.size()]));
		}
		return lst;
	}
}
