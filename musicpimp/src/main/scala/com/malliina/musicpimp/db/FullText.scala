package com.malliina.musicpimp.db

import com.malliina.database.DoobieDatabase
import com.malliina.musicpimp.cloud.{Search, SearchOrder, SearchScope}
import com.malliina.util.AppLogger
import doobie.implicits.toSqlInterpolator
import doobie.util.fragment.Fragment

object FullText:
  private val log = AppLogger(getClass)

class FullText[F[_]](val db: DoobieDatabase[F]) extends DoobieMappings:
  def list(query: Search): F[List[DataTrack]] = db.run:
    val where = query.term.fold(Fragment.empty): searchTerm =>
      val words = searchTerm.split(" ")
      val commaSeparated = words.mkString(",")
      val condition = query.scope.getOrElse(SearchScope.FreeText) match
        case SearchScope.Album  => fr0"MATCH(album) AGAINST($commaSeparated)"
        case SearchScope.Artist => fr0"MATCH(artist) AGAINST($commaSeparated)"
        case SearchScope.Song   => fr0"MATCH(title) AGAINST($commaSeparated)"
        case _                  => fr0"MATCH(title, artist, album) AGAINST($commaSeparated)"
      fr0"where $condition"
    val effectiveOrder =
      query.order.getOrElse(if query.term.isEmpty then SearchOrder.Random else SearchOrder.Best)
    val ordering = effectiveOrder match
      case SearchOrder.Best   => Fragment.empty
      case SearchOrder.Name   => fr0"order by T.TITLE"
      case SearchOrder.Random => fr0"order by rand()"
    sql"""select T.ID,T.TITLE,T.ARTIST,T.ALBUM,T.DURATION,T.SIZE,T.PATH,T.FOLDER
          from TRACKS T
          $where $ordering
          limit ${query.limit}"""
      .query[DataTrack]
      .to[List]
