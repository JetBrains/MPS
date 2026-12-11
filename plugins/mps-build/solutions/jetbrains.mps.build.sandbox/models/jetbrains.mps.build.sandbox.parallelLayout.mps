<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:9099385d-8b6b-439e-bc0d-52f7e7d58dc8(jetbrains.mps.build.sandbox.parallelLayout)">
  <persistence version="9" />
  <languages>
    <use id="798100da-4f0a-421a-b991-71f8c50ce5d2" name="jetbrains.mps.build" version="0" />
    <use id="0cf935df-4699-4e9c-a132-fa109541cba3" name="jetbrains.mps.build.mps" version="8" />
  </languages>
  <imports />
  <registry>
    <language id="798100da-4f0a-421a-b991-71f8c50ce5d2" name="jetbrains.mps.build">
      <concept id="5481553824944787378" name="jetbrains.mps.build.structure.BuildSourceProjectRelativePath" flags="ng" index="55IIr" />
      <concept id="9126048691955220717" name="jetbrains.mps.build.structure.BuildLayout_File" flags="ng" index="28jJK3">
        <child id="9126048691955220762" name="path" index="28jJRO" />
      </concept>
      <concept id="2755237150521975431" name="jetbrains.mps.build.structure.BuildVariableMacroInitWithString" flags="ng" index="aVJcg">
        <child id="2755237150521975437" name="value" index="aVJcq" />
      </concept>
      <concept id="7321017245476976379" name="jetbrains.mps.build.structure.BuildRelativePath" flags="ng" index="iG8Mu">
        <child id="7321017245477039051" name="compositePart" index="iGT6I" />
      </concept>
      <concept id="3767587139141066978" name="jetbrains.mps.build.structure.BuildVariableMacro" flags="ng" index="2kB4xC">
        <child id="2755237150521975432" name="initialValue" index="aVJcv" />
      </concept>
      <concept id="6967233722066057020" name="jetbrains.mps.build.structure.BuildLayout_War" flags="ng" index="2ury4r" />
      <concept id="5637150433924385927" name="jetbrains.mps.build.structure.BuildLayout_EchoText" flags="ng" index="2DIUbO">
        <child id="5637150433924385929" name="lines" index="2DIUbU" />
        <child id="5637150433924385928" name="fileName" index="2DIUbV" />
      </concept>
      <concept id="4380385936562003279" name="jetbrains.mps.build.structure.BuildString" flags="ng" index="NbPM2">
        <child id="4903714810883783243" name="parts" index="3MwsjC" />
      </concept>
      <concept id="8618885170173601777" name="jetbrains.mps.build.structure.BuildCompositePath" flags="nn" index="2Ry0Ak">
        <property id="8618885170173601779" name="head" index="2Ry0Am" />
        <child id="8618885170173601778" name="tail" index="2Ry0An" />
      </concept>
      <concept id="2539347366864541544" name="jetbrains.mps.build.structure.BuildSourceArchiveRelativePath" flags="ng" index="30tkmh">
        <child id="2539347366864648268" name="archivePath" index="30tYEP" />
      </concept>
      <concept id="7389400916848050074" name="jetbrains.mps.build.structure.BuildLayout_Jar" flags="ng" index="3981dx" />
      <concept id="7389400916848050071" name="jetbrains.mps.build.structure.BuildLayout_Zip" flags="ng" index="3981dG" />
      <concept id="7389400916848050060" name="jetbrains.mps.build.structure.BuildLayout_NamedContainer" flags="ng" index="3981dR">
        <child id="4380385936562148502" name="containerName" index="Nbhlr" />
      </concept>
      <concept id="7389400916848036984" name="jetbrains.mps.build.structure.BuildLayout_Folder" flags="ng" index="398223" />
      <concept id="5617550519002745364" name="jetbrains.mps.build.structure.BuildLayout" flags="ng" index="1l3spV" />
      <concept id="5617550519002745363" name="jetbrains.mps.build.structure.BuildProject" flags="ng" index="1l3spW">
        <property id="4915877860348071612" name="fileName" index="turDy" />
        <property id="5204048710541015587" name="internalBaseDirectory" index="2DA0ip" />
        <child id="4796668409958418110" name="scriptsDir" index="auvoZ" />
        <child id="6647099934206700656" name="plugins" index="10PD9s" />
        <child id="7389400916848080626" name="parts" index="3989C9" />
        <child id="5617550519002745378" name="macros" index="1l3spd" />
        <child id="5617550519002745372" name="layout" index="1l3spN" />
      </concept>
      <concept id="8577651205286814211" name="jetbrains.mps.build.structure.BuildLayout_Tar" flags="ng" index="1tmT9g" />
      <concept id="4701820937132344003" name="jetbrains.mps.build.structure.BuildLayout_Container" flags="ngI" index="1y1bJS">
        <property id="202713605712149018" name="parallel" index="19j5jD" />
        <child id="7389400916848037006" name="children" index="39821P" />
        <child id="3753348351247454767" name="threadCountExpression" index="1eso1v" />
      </concept>
      <concept id="841011766566059607" name="jetbrains.mps.build.structure.BuildStringNotEmpty" flags="ng" index="3_J27D" />
      <concept id="4903714810883702019" name="jetbrains.mps.build.structure.BuildTextStringPart" flags="ng" index="3Mxwew">
        <property id="4903714810883755350" name="text" index="3MwjfP" />
      </concept>
      <concept id="4903714810883702017" name="jetbrains.mps.build.structure.BuildVarRefStringPart" flags="ng" index="3Mxwey">
        <reference id="4903714810883702018" name="macro" index="3Mxwex" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="0cf935df-4699-4e9c-a132-fa109541cba3" name="jetbrains.mps.build.mps">
      <concept id="6592112598314498932" name="jetbrains.mps.build.mps.structure.BuildMps_IdeaPlugin" flags="ng" index="m$_wf">
        <property id="6592112598314498927" name="id" index="m$_wk" />
        <property id="4972001163784560067" name="pluginXmlProvided" index="1NdglO" />
        <child id="6592112598314498931" name="version" index="m$_w8" />
        <child id="6592112598314499021" name="name" index="m$_yQ" />
        <child id="6592112598314855574" name="containerName" index="m_cZH" />
      </concept>
      <concept id="6592112598314498926" name="jetbrains.mps.build.mps.structure.BuildMpsLayout_Plugin" flags="ng" index="m$_wl">
        <reference id="6592112598314801433" name="plugin" index="m_rDy" />
        <child id="3570488090019868128" name="packagingType" index="pUk7w" />
      </concept>
      <concept id="3570488090019868064" name="jetbrains.mps.build.mps.structure.BuildMpsLayout_ManualPluginLayoutType" flags="ng" index="pUk6w" />
      <concept id="868032131020265945" name="jetbrains.mps.build.mps.structure.BuildMPSPlugin" flags="ng" index="3b7kt6" />
    </language>
  </registry>
  <node concept="1l3spW" id="bgbJdbSKye">
    <property role="2DA0ip" value="." />
    <property role="TrG5h" value="parallelLayout" />
    <property role="turDy" value="parallelLayout.xml" />
    <node concept="55IIr" id="bgbJdbSKyf" role="auvoZ" />
    <node concept="1l3spV" id="bgbJdbSKyg" role="1l3spN">
      <property role="19j5jD" value="true" />
      <node concept="2DIUbO" id="bgbJdbSKyh" role="39821P">
        <node concept="3_J27D" id="bgbJdbSKyi" role="2DIUbV">
          <node concept="3Mxwew" id="bgbJdbSKyj" role="3MwsjC">
            <property role="3MwjfP" value="root.txt" />
          </node>
        </node>
        <node concept="NbPM2" id="bgbJdbSKyk" role="2DIUbU">
          <node concept="3Mxwew" id="bgbJdbSKyl" role="3MwsjC">
            <property role="3MwjfP" value="root remainder" />
          </node>
        </node>
      </node>
      <node concept="398223" id="bgbJdbSKym" role="39821P">
        <property role="TrG5h" value="folder-a" />
        <property role="19j5jD" value="true" />
        <node concept="3_J27D" id="bgbJdbSKyn" role="Nbhlr">
          <node concept="3Mxwew" id="bgbJdbSKyo" role="3MwsjC">
            <property role="3MwjfP" value="folder-a" />
          </node>
        </node>
        <node concept="2DIUbO" id="bgbJdbSKyp" role="39821P">
          <node concept="3_J27D" id="bgbJdbSKyq" role="2DIUbV">
            <node concept="3Mxwew" id="bgbJdbSKyr" role="3MwsjC">
              <property role="3MwjfP" value="remainder.txt" />
            </node>
          </node>
          <node concept="NbPM2" id="bgbJdbSKys" role="2DIUbU">
            <node concept="3Mxwew" id="bgbJdbSKyt" role="3MwsjC">
              <property role="3MwjfP" value="folder remainder" />
            </node>
          </node>
        </node>
        <node concept="3981dG" id="bgbJdbSKyu" role="39821P">
          <property role="TrG5h" value="first.zip" />
          <node concept="3_J27D" id="bgbJdbSKyv" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKyw" role="3MwsjC">
              <property role="3MwjfP" value="first.zip" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKyx" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKyy" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKyz" role="3MwsjC">
                <property role="3MwjfP" value="first.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKy$" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKy_" role="3MwsjC">
                <property role="3MwjfP" value="first archive" />
              </node>
            </node>
          </node>
        </node>
        <node concept="398223" id="bgbJdbSKyA" role="39821P">
          <property role="TrG5h" value="nested" />
          <node concept="3_J27D" id="bgbJdbSKyB" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKyC" role="3MwsjC">
              <property role="3MwjfP" value="nested" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKyD" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKyE" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKyF" role="3MwsjC">
                <property role="3MwjfP" value="nested.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKyG" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKyH" role="3MwsjC">
                <property role="3MwjfP" value="nested folder" />
              </node>
            </node>
          </node>
          <node concept="28jJK3" id="5nyfdFaqspB" role="39821P">
            <node concept="30tkmh" id="5nyfdFaqspC" role="28jJRO">
              <node concept="55IIr" id="5nyfdFaqspD" role="30tYEP">
                <node concept="2Ry0Ak" id="5nyfdFaqspE" role="iGT6I">
                  <property role="2Ry0Am" value="samples" />
                  <node concept="2Ry0Ak" id="5nyfdFaqspF" role="2Ry0An">
                    <property role="2Ry0Am" value="parallel-input.zip" />
                  </node>
                </node>
              </node>
              <node concept="2Ry0Ak" id="5nyfdFaqspG" role="iGT6I">
                <property role="2Ry0Am" value="from-zip.txt" />
              </node>
            </node>
          </node>
        </node>
        <node concept="NbPM2" id="3gm$B1UqP4q" role="1eso1v">
          <node concept="3Mxwew" id="3gm$B1UqP4r" role="3MwsjC">
            <property role="3MwjfP" value="1" />
          </node>
        </node>
      </node>
      <node concept="3981dG" id="bgbJdbSKyI" role="39821P">
        <property role="TrG5h" value="bundle.zip" />
        <property role="19j5jD" value="true" />
        <node concept="3_J27D" id="bgbJdbSKyJ" role="Nbhlr">
          <node concept="3Mxwew" id="bgbJdbSKyK" role="3MwsjC">
            <property role="3MwjfP" value="bundle.zip" />
          </node>
        </node>
        <node concept="2DIUbO" id="bgbJdbSKyL" role="39821P">
          <node concept="3_J27D" id="bgbJdbSKyM" role="2DIUbV">
            <node concept="3Mxwew" id="bgbJdbSKyN" role="3MwsjC">
              <property role="3MwjfP" value="remainder.txt" />
            </node>
          </node>
          <node concept="NbPM2" id="bgbJdbSKyO" role="2DIUbU">
            <node concept="3Mxwew" id="bgbJdbSKyP" role="3MwsjC">
              <property role="3MwjfP" value="archive remainder" />
            </node>
          </node>
        </node>
        <node concept="3981dx" id="bgbJdbSKyQ" role="39821P">
          <property role="TrG5h" value="inside.jar" />
          <node concept="3_J27D" id="bgbJdbSKyR" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKyS" role="3MwsjC">
              <property role="3MwjfP" value="inside.jar" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKyT" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKyU" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKyV" role="3MwsjC">
                <property role="3MwjfP" value="inside.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKyW" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKyX" role="3MwsjC">
                <property role="3MwjfP" value="inside jar" />
              </node>
            </node>
          </node>
          <node concept="28jJK3" id="5nyfdFaqspH" role="39821P">
            <node concept="30tkmh" id="5nyfdFaqspI" role="28jJRO">
              <node concept="55IIr" id="5nyfdFaqspJ" role="30tYEP">
                <node concept="2Ry0Ak" id="5nyfdFaqspK" role="iGT6I">
                  <property role="2Ry0Am" value="samples" />
                  <node concept="2Ry0Ak" id="5nyfdFaqspL" role="2Ry0An">
                    <property role="2Ry0Am" value="parallel-input.jar" />
                  </node>
                </node>
              </node>
              <node concept="2Ry0Ak" id="5nyfdFaqspM" role="iGT6I">
                <property role="2Ry0Am" value="from-jar.txt" />
              </node>
            </node>
          </node>
        </node>
        <node concept="398223" id="bgbJdbSKyY" role="39821P">
          <property role="TrG5h" value="content" />
          <node concept="3_J27D" id="bgbJdbSKyZ" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKz0" role="3MwsjC">
              <property role="3MwjfP" value="content" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKz1" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKz2" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKz3" role="3MwsjC">
                <property role="3MwjfP" value="content.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKz4" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKz5" role="3MwsjC">
                <property role="3MwjfP" value="archive folder" />
              </node>
            </node>
          </node>
        </node>
        <node concept="NbPM2" id="3gm$B1UqP4s" role="1eso1v">
          <node concept="3Mxwew" id="3gm$B1UqP4t" role="3MwsjC">
            <property role="3MwjfP" value="3" />
          </node>
        </node>
      </node>
      <node concept="3981dx" id="bgbJdbSKz6" role="39821P">
        <property role="TrG5h" value="plain.jar" />
        <node concept="3_J27D" id="bgbJdbSKz7" role="Nbhlr">
          <node concept="3Mxwew" id="bgbJdbSKz8" role="3MwsjC">
            <property role="3MwjfP" value="plain.jar" />
          </node>
        </node>
        <node concept="398223" id="bgbJdbSKz9" role="39821P">
          <property role="TrG5h" value="left" />
          <node concept="3_J27D" id="bgbJdbSKza" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKzb" role="3MwsjC">
              <property role="3MwjfP" value="left" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKzc" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKzd" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKze" role="3MwsjC">
                <property role="3MwjfP" value="left.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKzf" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKzg" role="3MwsjC">
                <property role="3MwjfP" value="left contents" />
              </node>
            </node>
          </node>
        </node>
        <node concept="398223" id="bgbJdbSKzh" role="39821P">
          <property role="TrG5h" value="right" />
          <node concept="3_J27D" id="bgbJdbSKzi" role="Nbhlr">
            <node concept="3Mxwew" id="bgbJdbSKzj" role="3MwsjC">
              <property role="3MwjfP" value="right" />
            </node>
          </node>
          <node concept="2DIUbO" id="bgbJdbSKzk" role="39821P">
            <node concept="3_J27D" id="bgbJdbSKzl" role="2DIUbV">
              <node concept="3Mxwew" id="bgbJdbSKzm" role="3MwsjC">
                <property role="3MwjfP" value="right.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="bgbJdbSKzn" role="2DIUbU">
              <node concept="3Mxwew" id="bgbJdbSKzo" role="3MwsjC">
                <property role="3MwjfP" value="right contents" />
              </node>
            </node>
          </node>
        </node>
        <node concept="NbPM2" id="3gm$B1UqP4u" role="1eso1v">
          <node concept="3Mxwew" id="3gm$B1UqP4v" role="3MwsjC">
            <property role="3MwjfP" value="4" />
          </node>
        </node>
      </node>
      <node concept="398223" id="3vY9EmFgnwq" role="39821P">
        <property role="19j5jD" value="true" />
        <node concept="3_J27D" id="3vY9EmFgnwr" role="Nbhlr">
          <node concept="3Mxwew" id="3vY9EmFgnws" role="3MwsjC">
            <property role="3MwjfP" value="single" />
          </node>
        </node>
        <node concept="2DIUbO" id="3vY9EmFgnwt" role="39821P">
          <node concept="3_J27D" id="3vY9EmFgnwu" role="2DIUbV">
            <node concept="3Mxwew" id="3vY9EmFgnwv" role="3MwsjC">
              <property role="3MwjfP" value="remainder.txt" />
            </node>
          </node>
          <node concept="NbPM2" id="3vY9EmFgnww" role="2DIUbU">
            <node concept="3Mxwew" id="3vY9EmFgnwx" role="3MwsjC">
              <property role="3MwjfP" value="single remainder" />
            </node>
          </node>
        </node>
        <node concept="398223" id="3vY9EmFgnwy" role="39821P">
          <property role="19j5jD" value="true" />
          <node concept="3_J27D" id="3vY9EmFgnwz" role="Nbhlr">
            <node concept="3Mxwew" id="3vY9EmFgnw$" role="3MwsjC">
              <property role="3MwjfP" value="only" />
            </node>
          </node>
          <node concept="2DIUbO" id="3vY9EmFgnw_" role="39821P">
            <node concept="3_J27D" id="3vY9EmFgnwA" role="2DIUbV">
              <node concept="3Mxwew" id="3vY9EmFgnwB" role="3MwsjC">
                <property role="3MwjfP" value="leaf.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="3vY9EmFgnwC" role="2DIUbU">
              <node concept="3Mxwew" id="3vY9EmFgnwD" role="3MwsjC">
                <property role="3MwjfP" value="zero branch contents" />
              </node>
            </node>
          </node>
          <node concept="28jJK3" id="3vY9EmFgnwE" role="39821P">
            <node concept="30tkmh" id="3vY9EmFgnwF" role="28jJRO">
              <node concept="55IIr" id="3vY9EmFgnwG" role="30tYEP">
                <node concept="2Ry0Ak" id="3vY9EmFgnwH" role="iGT6I">
                  <property role="2Ry0Am" value="samples" />
                  <node concept="2Ry0Ak" id="3vY9EmFgnwI" role="2Ry0An">
                    <property role="2Ry0Am" value="parallel-input.zip" />
                  </node>
                </node>
              </node>
              <node concept="2Ry0Ak" id="3vY9EmFgnwJ" role="iGT6I">
                <property role="2Ry0Am" value="from-zip.txt" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="1tmT9g" id="4$86ALNAyHv" role="39821P">
        <property role="19j5jD" value="true" />
        <node concept="3_J27D" id="4$86ALNAyHw" role="Nbhlr">
          <node concept="3Mxwew" id="4$86ALNAyHx" role="3MwsjC">
            <property role="3MwjfP" value="bundle.tar" />
          </node>
        </node>
        <node concept="2DIUbO" id="4$86ALNAyHy" role="39821P">
          <node concept="3_J27D" id="4$86ALNAyHz" role="2DIUbV">
            <node concept="3Mxwew" id="4$86ALNAyH$" role="3MwsjC">
              <property role="3MwjfP" value="remainder.txt" />
            </node>
          </node>
          <node concept="NbPM2" id="4$86ALNAyH_" role="2DIUbU">
            <node concept="3Mxwew" id="4$86ALNAyHA" role="3MwsjC">
              <property role="3MwjfP" value="tar remainder" />
            </node>
          </node>
        </node>
        <node concept="398223" id="4$86ALNAyHB" role="39821P">
          <node concept="3_J27D" id="4$86ALNAyHC" role="Nbhlr">
            <node concept="3Mxwew" id="4$86ALNAyHD" role="3MwsjC">
              <property role="3MwjfP" value="left" />
            </node>
          </node>
          <node concept="2DIUbO" id="4$86ALNAyHE" role="39821P">
            <node concept="3_J27D" id="4$86ALNAyHF" role="2DIUbV">
              <node concept="3Mxwew" id="4$86ALNAyHG" role="3MwsjC">
                <property role="3MwjfP" value="left.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="4$86ALNAyHH" role="2DIUbU">
              <node concept="3Mxwew" id="4$86ALNAyHI" role="3MwsjC">
                <property role="3MwjfP" value="tar left" />
              </node>
            </node>
          </node>
        </node>
        <node concept="398223" id="4$86ALNAyHJ" role="39821P">
          <node concept="3_J27D" id="4$86ALNAyHK" role="Nbhlr">
            <node concept="3Mxwew" id="4$86ALNAyHL" role="3MwsjC">
              <property role="3MwjfP" value="right" />
            </node>
          </node>
          <node concept="2DIUbO" id="4$86ALNAyHM" role="39821P">
            <node concept="3_J27D" id="4$86ALNAyHN" role="2DIUbV">
              <node concept="3Mxwew" id="4$86ALNAyHO" role="3MwsjC">
                <property role="3MwjfP" value="right.txt" />
              </node>
            </node>
            <node concept="NbPM2" id="4$86ALNAyHP" role="2DIUbU">
              <node concept="3Mxwew" id="4$86ALNAyHQ" role="3MwsjC">
                <property role="3MwjfP" value="tar right" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2ury4r" id="4$86ALNAyHR" role="39821P">
        <node concept="3_J27D" id="4$86ALNAyHS" role="Nbhlr">
          <node concept="3Mxwew" id="4$86ALNAyHT" role="3MwsjC">
            <property role="3MwjfP" value="app.war" />
          </node>
        </node>
        <node concept="2DIUbO" id="4$86ALNAyHU" role="39821P">
          <node concept="3_J27D" id="4$86ALNAyHV" role="2DIUbV">
            <node concept="3Mxwew" id="4$86ALNAyHW" role="3MwsjC">
              <property role="3MwjfP" value="index.html" />
            </node>
          </node>
          <node concept="NbPM2" id="4$86ALNAyHX" role="2DIUbU">
            <node concept="3Mxwew" id="4$86ALNAyHY" role="3MwsjC">
              <property role="3MwjfP" value="web contents" />
            </node>
          </node>
        </node>
      </node>
      <node concept="m$_wl" id="4$86ALNAyI6" role="39821P">
        <ref role="m_rDy" node="4$86ALNAyHZ" resolve="test.parallel.layout" />
        <node concept="pUk6w" id="4$86ALNAyI7" role="pUk7w" />
        <node concept="398223" id="4$86ALNAyI8" role="39821P">
          <node concept="3_J27D" id="4$86ALNAyI9" role="Nbhlr">
            <node concept="3Mxwew" id="4$86ALNAyIa" role="3MwsjC">
              <property role="3MwjfP" value="lib" />
            </node>
          </node>
          <node concept="3981dx" id="4$86ALNAyIb" role="39821P">
            <node concept="3_J27D" id="4$86ALNAyIc" role="Nbhlr">
              <node concept="3Mxwew" id="4$86ALNAyId" role="3MwsjC">
                <property role="3MwjfP" value="parallel-plugin.jar" />
              </node>
            </node>
            <node concept="398223" id="4$86ALNAyIe" role="39821P">
              <node concept="3_J27D" id="4$86ALNAyIf" role="Nbhlr">
                <node concept="3Mxwew" id="4$86ALNAyIg" role="3MwsjC">
                  <property role="3MwjfP" value="META-INF" />
                </node>
              </node>
              <node concept="28jJK3" id="4$86ALNAOgK" role="39821P">
                <node concept="55IIr" id="4$86ALNAOgL" role="28jJRO">
                  <node concept="2Ry0Ak" id="4$86ALNAOgM" role="iGT6I">
                    <property role="2Ry0Am" value="samples" />
                    <node concept="2Ry0Ak" id="4$86ALNAOgN" role="2Ry0An">
                      <property role="2Ry0Am" value="parallel-plugin" />
                      <node concept="2Ry0Ak" id="4$86ALNAOgO" role="2Ry0An">
                        <property role="2Ry0Am" value="plugin.xml" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="NbPM2" id="3gm$B1UqP4o" role="1eso1v">
        <node concept="3Mxwey" id="3gm$B1VqRN_" role="3MwsjC">
          <ref role="3Mxwex" node="3gm$B1VqRNy" resolve="parallel.layout.threads" />
        </node>
      </node>
    </node>
    <node concept="m$_wf" id="4$86ALNAyHZ" role="3989C9">
      <property role="m$_wk" value="test.parallel.layout" />
      <property role="1NdglO" value="true" />
      <node concept="3_J27D" id="4$86ALNAyI0" role="m$_yQ">
        <node concept="3Mxwew" id="4$86ALNAyI1" role="3MwsjC">
          <property role="3MwjfP" value="Parallel Layout Fixture" />
        </node>
      </node>
      <node concept="3_J27D" id="4$86ALNAyI2" role="m_cZH">
        <node concept="3Mxwew" id="4$86ALNAyI3" role="3MwsjC">
          <property role="3MwjfP" value="parallel-plugin" />
        </node>
      </node>
      <node concept="3_J27D" id="4$86ALNAyI4" role="m$_w8">
        <node concept="3Mxwew" id="4$86ALNAyI5" role="3MwsjC">
          <property role="3MwjfP" value="1.0" />
        </node>
      </node>
    </node>
    <node concept="3b7kt6" id="4$86ALNAOgJ" role="10PD9s" />
    <node concept="2kB4xC" id="3gm$B1VqRNy" role="1l3spd">
      <property role="TrG5h" value="parallel.layout.threads" />
      <node concept="aVJcg" id="3gm$B1VqRNz" role="aVJcv">
        <node concept="NbPM2" id="3gm$B1VqRN$" role="aVJcq">
          <node concept="3Mxwew" id="3gm$B1UqP4p" role="3MwsjC">
            <property role="3MwjfP" value="2" />
          </node>
        </node>
      </node>
    </node>
  </node>
</model>

