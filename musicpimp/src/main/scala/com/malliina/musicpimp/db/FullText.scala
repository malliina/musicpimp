package com.malliina.musicpimp.db

import com.malliina.database.DoobieDatabase
import com.malliina.musicpimp.cloud.SearchOrder
import com.malliina.musicpimp.db.FullText.log
import com.malliina.util.AppLogger
import com.malliina.values.{NonBlank, NonNeg}
import doobie.implicits.toSqlInterpolator
import doobie.util.fragment.Fragment

object FullText:
  private val log = AppLogger(getClass)

class FullText[F[_]](val db: DoobieDatabase[F]) extends DoobieMappings:
  def list(order: SearchOrder, limit: NonNeg): F[List[DataTrack]] =
    val filter = order match
      case SearchOrder.Name   => fr"order by T.TITLE"
      case SearchOrder.Random => fr"order by rand()"
    queryTracks(filter, limit)

  def fullText(searchTerm: NonBlank, limit: NonNeg): F[List[DataTrack]] =
    log.debug(s"Querying: '$searchTerm'...")
    val words = searchTerm.split(" ")
    val commaSeparated = words.mkString(",")
    val filter = fr0"where MATCH(title, artist, album) AGAINST($commaSeparated)"
    queryTracks(filter, limit)

  private def queryTracks(filter: Fragment, limit: NonNeg): F[List[DataTrack]] = db.run:
    sql"""select T.ID,T.TITLE,T.ARTIST,T.ALBUM,T.DURATION,T.SIZE,T.PATH,T.FOLDER
          from TRACKS T
          $filter
          limit $limit"""
      .query[DataTrack]
      .to[List]
