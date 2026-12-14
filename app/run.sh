#!/bin/bash
cd "$(dirname "$0")"
FX=~/java/javafx-sdk/lib
rm -rf out
javac --module-path $FX --add-modules javafx.controls,javafx.fxml -d out $(find src -name "*.java") || exit 1
cp -r src/GUI/FXML src/GUI/CSS out/GUI/
java --module-path $FX --add-modules javafx.controls,javafx.fxml -cp out GUI.CODE.MainFX
