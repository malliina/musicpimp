package com.malliina.musicpimp

import cats.data.NonEmptyList
import io.circe.Codec

case class SettingsLang(
  usingServer: String,
  asUser: String,
  chooseLanguage: String,
  signIn: String,
  signOut: String,
  version: String
) derives Codec.AsObject

case class SignInLang(
  server: String,
  serverInstructions: String,
  next: String,
  serverEmptyError: String,
  username: String,
  signInTo: String,
  usernameInstructions: String,
  toContinue: String,
  usernameEmptyError: String,
  password: String,
  passwordPrefix: String,
  passwordSuffix: String,
  passwordEmptyError: String,
  test: String,
  version: String,
  connected: String,
  invalidCredentials: String,
  testFailed: String,
  save: String
) derives Codec.AsObject

case class MusicLang(library: String, popular: String, recent: String, playlists: String)
  derives Codec.AsObject

case class Language(
  code: String,
  name: String
) derives Codec.AsObject

case class Lang(
  language: Language,
  appName: String,
  settings: SettingsLang,
  signIn: SignInLang,
  music: MusicLang
) derives Codec.AsObject

object Lang:
  val en = Lang(
    Language("en", "English"),
    "MusicPimp",
    SettingsLang(
      "Using server",
      "as",
      "Choose Language",
      "Sign in",
      "Sign out",
      "Version"
    ),
    SignInLang(
      "Server",
      "Enter server to continue.",
      "Continue",
      "Please provide a server.",
      "Username",
      "Sign in to",
      "Enter username for",
      "to continue.",
      "Please provide a username.",
      "Password",
      "Enter password for",
      "to continue.",
      "Please provide a password.",
      "Test",
      "Version",
      "Connected to MusicPimp",
      "Invalid credentials.",
      "Test failed.",
      "Save"
    ),
    MusicLang("Library", "Popular", "Recent", "Playlists")
  )
  val sv = Lang(
    Language("sv", "Svenska"),
    "MusicPimp",
    SettingsLang(
      "Använder server",
      "som",
      "Välj språk",
      "Logga in",
      "Logga ut",
      "Version"
    ),
    SignInLang(
      "Server",
      "Mata in servern för att fortsätta.",
      "Fortsätta",
      "Mata in en server.",
      "Användarnamn",
      "Logga in till",
      "Mata in användarnamn till",
      "för att fortsätta.",
      "Mata in användarnamn.",
      "Lösenord",
      "Ange lösenord för",
      "för att fortsätta.",
      "Ange lösenord.",
      "Testa",
      "Version",
      "Kopplad till MusicPimp",
      "Felaktig information.",
      "Testet misslyckades.",
      "Spara"
    ),
    MusicLang("Bibliotek", "Populära", "Nyliga", "Spellistor")
  )
  val fi = Lang(
    Language("fi", "Finnish"),
    "MusicPimp",
    SettingsLang(
      "Käyttää palvelinta",
      "käyttäjällä",
      "Valitse kieli",
      "Kirjaudu sisään",
      "Kirjaudu ulos",
      "Version"
    ),
    SignInLang(
      "Palvelin",
      "Syötä palvelin.",
      "Jatka",
      "Syötä palvelin.",
      "Käyttäjätunnus",
      "Kirjaudu sisään palvelimelle",
      "Syötä käyttäjätunnus palvelimelle",
      "jatkaaksesi.",
      "Syötä käyttäjätunnus.",
      "Salasana",
      "Syötä käyttäjän",
      "salasana.",
      "Ange lösenord.",
      "Testa",
      "Version",
      "Kopplad till MusicPimp",
      "Felaktig information.",
      "Testet misslyckades.",
      "Spara"
    ),
    MusicLang("Kirjasto", "Suositut", "Viimeisimmät", "Soittolistat")
  )

case class ClientConf(languages: NonEmptyList[Lang]) derives Codec.AsObject

object ClientConf:
  val default = ClientConf(NonEmptyList.of(Lang.en, Lang.sv, Lang.fi))
