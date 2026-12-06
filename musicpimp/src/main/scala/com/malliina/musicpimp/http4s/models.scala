package com.malliina.musicpimp.http4s

import com.malliina.http.Errors
import com.malliina.http4s.QueryParsers
//import com.malliina.musicpimp.cloud.Search.{nonBlankDecoder, nonNegDecoder, searchOrderDecoder}
import com.malliina.musicpimp.cloud.SearchOrder
import com.malliina.musicpimp.js.SearchStrings
import com.malliina.values.Literals.nonNeg
import com.malliina.values.{NonBlank, NonNeg}
import org.http4s.Query

case class RemoveToken(token: String, platform: String)

//case class SearchQuery(term: Option[NonBlank], limit: Option[NonNeg]):
//  val DefaultLimit: NonNeg = 1000.nonNeg
//  def limitOrDefault = limit.getOrElse(DefaultLimit)
//
//object SearchQuery:
//  def parse(query: Query): Either[Errors, SearchQuery] =
//    for
//      term <- QueryParsers.parseOptE[NonBlank](query, SearchStrings.TermKey)
//      limit <- QueryParsers.parseOptE[NonNeg](query, SearchStrings.LimitKey)
//      order <- QueryParsers.parseOrDefault[SearchOrder](query, SearchOrder.Key, SearchOrder.Random)
//    yield SearchQuery(term, limit)
