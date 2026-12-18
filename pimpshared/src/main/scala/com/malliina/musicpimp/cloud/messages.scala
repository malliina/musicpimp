package com.malliina.musicpimp.cloud

import com.malliina.http.Errors
import com.malliina.http4s.QueryParsers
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

enum SearchScope(val name: String):
  case Album extends SearchScope("album")
  case Artist extends SearchScope("artist")
  case Genre extends SearchScope("genre")
  case FreeText extends SearchScope("freeText")
  case Song extends SearchScope("song")

object SearchScope extends StringEnumCompanion[SearchScope]:
  val Key = "scope"
  override def all: Seq[SearchScope] = Seq(Album, Artist, Genre, FreeText, Song)
  override def write(t: SearchScope): String = t.name

enum SearchOrder(val name: String):
  case Best extends SearchOrder("best")
  case Name extends SearchOrder("name")
  case Random extends SearchOrder("random")

object SearchOrder extends StringEnumCompanion[SearchOrder]:
  val Key = "order"
  override def all: Seq[SearchOrder] = Seq(Best, Name, Random)
  override def write(t: SearchOrder): String = t.name

case class Search(term: Option[NonBlank], order: Option[SearchOrder], scope: Option[SearchScope], limit: NonNeg) extends PimpMessage derives Codec.AsObject

object Search:
  def queryDecoder[T, C <: ValidatingCompanion[String, T]](c: C): QueryParamDecoder[T] =
    QueryParamDecoder.stringQueryParamDecoder.emap: s =>
      c.build(s).left.map(err => ParseFailure(err.message, err.message))
  given searchOrderDecoder: QueryParamDecoder[SearchOrder] = queryDecoder(SearchOrder)
  given searchScopeDecoder: QueryParamDecoder[SearchScope] = queryDecoder(SearchScope)
  given nonBlankDecoder: QueryParamDecoder[NonBlank] = queryDecoder(NonBlank)
  given nonNegDecoder: QueryParamDecoder[NonNeg] = QueryParamDecoder.intQueryParamDecoder.emap: int =>
    NonNeg(int).left.map(err => ParseFailure(err.message, err.message))

  val DefaultSearchLimit: NonNeg = 100.nonNeg

  extension (q: Query)
    def parseOptE[T: QueryParamDecoder](key: String): Either[Errors, Option[T]] =
      QueryParsers.parseOptE[T](q, key)
    def parseOrDefault[T: QueryParamDecoder](key: String, default: T): Either[Errors, T] =
      QueryParsers.parseOrDefault[T](q, key, default)

  def apply(query: Query): Either[Errors, Search] =
    for
      q <- query.parseOptE[NonBlank](PimpStrings.Term)
      limit <- query.parseOrDefault[NonNeg](PimpStrings.Limit, DefaultSearchLimit)
      order <- query.parseOptE[SearchOrder](SearchOrder.Key)
      scope <- query.parseOptE[SearchScope](SearchScope.Key)
    yield Search(q, order, scope, limit)

case object GetAlarms extends PimpMessage

case class Authenticate(username: Username, password: Password) extends PimpMessage
  derives Codec.AsObject

case class GetMeta(id: TrackID) extends PimpMessage derives Codec.AsObject
