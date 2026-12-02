package com.mexel.frmk.db.mapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class BigdecimalMapper extends DbMapper<BigDecimal> {

	@Override
	protected Collection<BigDecimal> doMap(ResultSet rs)throws SQLException {
		List<BigDecimal> lst = new ArrayList<BigDecimal>();
		while (rs.next()) {
			lst.add(rs.getBigDecimal(1));
		}
		return lst;
	}
}
