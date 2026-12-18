package com.malliina.musicpimp.models

import com.malliina.values.{Password, Username}

case class NewUser(username: Username, pass: Password, passAgain: Password):
  def passwordsMatch = pass == passAgain

case class RemoveToken(token: String, platform: String)
