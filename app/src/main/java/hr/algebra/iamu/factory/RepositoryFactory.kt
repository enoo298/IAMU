package hr.algebra.iamu.factory

import android.content.Context
import hr.algebra.iamu.dao.TvSqlHelper


fun getTvRepository(context: Context?) = TvSqlHelper(context)
