package com.malliina.musicpimp.cloud

import com.malliina.http.Errors
import com.malliina.http4s.QueryParsers
import com.malliina.musicpimp.cloud.SearchOrder.Random
import com.malliina.musicpimp.json.PimpStrings
import com.malliina.musicpimp.models.{FolderID, PlaylistID, TrackID}
import com.malliina.play.ContentRange
import com.malliina.values.Literals.nonNeg
import com.malliina.values.{NonBlank, NonNeg, Password, StringEnumCompanion, Username, ValidatingCompanion}
import io.circe.Codec
import org.http4s.{ParseFailure, Query, QueryParamDecoder}

trait PimpMessage

trait UserMessage extends PimpMessage:
  def username: Username

case object PingMessage extends PimpMessage
case object PongMessage extends PimpMessage
case object PingAuth extends PimpMessage
case object RootFolder extends PimpMessage

case class GetFolder(id: FolderID) extends PimpMessage derives Codec.AsObject

case class GetTrack(id: TrackID) extends PimpMessage derives Codec.AsObject

case class GetPlaylistById(id: PlaylistID) extends PimpMessage derives Codec.AsObject

case class DeletePlaylistById(id: PlaylistID) extends PimpMessage derives Codec.AsObject

case class RangedTrack(id: TrackID, range: ContentRange) extends PimpMessage derives Codec.AsObject

case class TrackRequest(id: TrackID, range: Option[ContentRange]) extends PimpMessage
  derives Codec.AsObject

enum SearchOrder(val name: String):
  case Name extends SearchOrder("name")
  case Random extends SearchOrder("random")

object SearchOrder extends StringEnumCompanion[SearchOrder]:
  val Key = "order"
  override def all: Seq[SearchOrder] = Seq(Name, Random)
  override def write(t: SearchOrder): String = t.name

case class Search(term: Option[NonBlank], order: Option[SearchOrder], limit: NonNeg) extends PimpMessage derives Codec.AsObject

object Search:
  def queryDecoder[T, C <: ValidatingCompanion[String, T]](c: C): QueryParamDecoder[T] =
    QueryParamDecoder.stringQueryParamDecoder.emap: s =>
      c.build(s).left.map(err => ParseFailure(err.message, err.message))
  given searchOrderDecoder: QueryParamDecoder[SearchOrder] = queryDecoder(SearchOrder)
  given nonBlankDecoder: QueryParamDecoder[NonBlank] = queryDecoder(NonBlank)
  given nonNegDecoder: QueryParamDecoder[NonNeg] = QueryParamDecoder.intQueryParamDecoder.emap: int =>
    NonNeg(int).left.map(err => ParseFailure(err.message, err.message))

  val DefaultSearchLimit: NonNeg = 100.nonNeg

  def apply(query: Query): Either[Errors, Search] =
    for
      q <- QueryParsers.parseOptE[NonBlank](query, PimpStrings.Term)
      limit <- QueryParsers.parseOrDefault[NonNeg](query, PimpStrings.Limit, DefaultSearchLimit)
      order <- QueryParsers.parseOptE[SearchOrder](query, SearchOrder.Key)
    yield Search(q, order, limit)

case object GetAlarms extends PimpMessage

case class Authenticate(username: Username, password: Password) extends PimpMessage
  derives Codec.AsObject

case class GetMeta(id: TrackID) extends PimpMessage derives Codec.AsObject
