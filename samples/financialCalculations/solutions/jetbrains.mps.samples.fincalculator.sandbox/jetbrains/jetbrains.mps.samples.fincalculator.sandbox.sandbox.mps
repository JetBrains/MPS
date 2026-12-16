<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:1ce92b75-a0c5-43f1-a14e-cfe3b58c497c(jetbrains.mps.samples.fincalculator.sandbox.sandbox)">
  <persistence version="9" />
  <languages>
    <use id="26b3d6d5-b99a-4ed6-83be-d2ea6f3627c2" name="jetbrains.mps.samples.fincalculator" version="0" />
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <use id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text" version="0" />
  </languages>
  <imports>
    <import index="npo5" ref="r:346759f7-f6a3-4d42-a3a1-c8d7b36649d7(jetbrains.mps.samples.fincalculator.support.runtime)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" implicit="true" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" implicit="true" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1082485599095" name="jetbrains.mps.baseLanguage.structure.BlockStatement" flags="nn" index="9aQIb">
        <child id="1082485599096" name="statements" index="9aQI4" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1153422305557" name="jetbrains.mps.baseLanguage.structure.LessThanOrEqualsExpression" flags="nn" index="2dkUwp" />
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="1239714755177" name="jetbrains.mps.baseLanguage.structure.AbstractUnaryNumberOperation" flags="nn" index="2$Kvd9">
        <child id="1239714902950" name="expression" index="2$L3a6" />
      </concept>
      <concept id="1095950406618" name="jetbrains.mps.baseLanguage.structure.DivExpression" flags="nn" index="FJ1c_" />
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1197029447546" name="jetbrains.mps.baseLanguage.structure.FieldReferenceOperation" flags="nn" index="2OwXpG">
        <reference id="1197029500499" name="fieldDeclaration" index="2Oxat5" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1070533707846" name="jetbrains.mps.baseLanguage.structure.StaticFieldReference" flags="nn" index="10M0yZ">
        <reference id="1144433057691" name="classifier" index="1PxDUh" />
      </concept>
      <concept id="1070534513062" name="jetbrains.mps.baseLanguage.structure.DoubleType" flags="in" index="10P55v" />
      <concept id="1068431474542" name="jetbrains.mps.baseLanguage.structure.VariableDeclaration" flags="ng" index="33uBYm">
        <child id="1068431790190" name="initializer" index="33vP2m" />
      </concept>
      <concept id="1513279640923991009" name="jetbrains.mps.baseLanguage.structure.IGenericClassCreator" flags="ngI" index="366HgL">
        <property id="1513279640906337053" name="inferTypeParams" index="373rjd" />
      </concept>
      <concept id="1092119917967" name="jetbrains.mps.baseLanguage.structure.MulExpression" flags="nn" index="17qRlL" />
      <concept id="1068498886296" name="jetbrains.mps.baseLanguage.structure.VariableReference" flags="nn" index="37vLTw">
        <reference id="1068581517664" name="variableDeclaration" index="3cqZAo" />
      </concept>
      <concept id="1068498886294" name="jetbrains.mps.baseLanguage.structure.AssignmentExpression" flags="nn" index="37vLTI" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="1111509017652" name="jetbrains.mps.baseLanguage.structure.FloatingPointConstant" flags="nn" index="3b6qkQ">
        <property id="1113006610751" name="value" index="$nhwW" />
      </concept>
      <concept id="1068580123152" name="jetbrains.mps.baseLanguage.structure.EqualsExpression" flags="nn" index="3clFbC" />
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
        <child id="1082485599094" name="ifFalseStatement" index="9aQIa" />
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
      </concept>
      <concept id="1068580123136" name="jetbrains.mps.baseLanguage.structure.StatementList" flags="sn" stub="5293379017992965193" index="3clFbS">
        <child id="1068581517665" name="statement" index="3cqZAp" />
      </concept>
      <concept id="1068580123137" name="jetbrains.mps.baseLanguage.structure.BooleanConstant" flags="nn" index="3clFbT">
        <property id="1068580123138" name="value" index="3clFbU" />
      </concept>
      <concept id="1068580320020" name="jetbrains.mps.baseLanguage.structure.IntegerConstant" flags="nn" index="3cmrfG">
        <property id="1068580320021" name="value" index="3cmrfH" />
      </concept>
      <concept id="1068581242875" name="jetbrains.mps.baseLanguage.structure.PlusExpression" flags="nn" index="3cpWs3" />
      <concept id="1068581242878" name="jetbrains.mps.baseLanguage.structure.ReturnStatement" flags="nn" index="3cpWs6">
        <child id="1068581517676" name="expression" index="3cqZAk" />
      </concept>
      <concept id="1068581242864" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement" flags="nn" index="3cpWs8">
        <child id="1068581242865" name="localVariableDeclaration" index="3cpWs9" />
      </concept>
      <concept id="1068581242869" name="jetbrains.mps.baseLanguage.structure.MinusExpression" flags="nn" index="3cpWsd" />
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1079359253375" name="jetbrains.mps.baseLanguage.structure.ParenthesizedExpression" flags="nn" index="1eOMI4">
        <child id="1079359253376" name="expression" index="1eOMHV" />
      </concept>
      <concept id="1081506762703" name="jetbrains.mps.baseLanguage.structure.GreaterThanExpression" flags="nn" index="3eOSWO" />
      <concept id="1081506773034" name="jetbrains.mps.baseLanguage.structure.LessThanExpression" flags="nn" index="3eOVzh" />
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
      </concept>
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk" />
      <concept id="1081773326031" name="jetbrains.mps.baseLanguage.structure.BinaryOperation" flags="nn" index="3uHJSO">
        <child id="1081773367579" name="rightExpression" index="3uHU7w" />
        <child id="1081773367580" name="leftExpression" index="3uHU7B" />
      </concept>
      <concept id="1163668896201" name="jetbrains.mps.baseLanguage.structure.TernaryOperatorExpression" flags="nn" index="3K4zz7">
        <child id="1163668914799" name="condition" index="3K4Cdx" />
        <child id="1163668922816" name="ifTrue" index="3K4E3e" />
        <child id="1163668934364" name="ifFalse" index="3K4GZi" />
      </concept>
      <concept id="1080120340718" name="jetbrains.mps.baseLanguage.structure.AndExpression" flags="nn" index="1Wc70l" />
      <concept id="8064396509828172209" name="jetbrains.mps.baseLanguage.structure.UnaryMinus" flags="nn" index="1ZRNhn" />
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <property id="1156234966388" name="shortDescription" index="OYnhT" />
      </concept>
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text">
      <concept id="155656958578482948" name="jetbrains.mps.lang.text.structure.Word" flags="nn" index="3oM_SD">
        <property id="155656958578482949" name="value" index="3oM_SC" />
      </concept>
      <concept id="2535923850359206929" name="jetbrains.mps.lang.text.structure.Text" flags="nn" index="1Pa9Pv">
        <child id="2535923850359210936" name="lines" index="1PaQFQ" />
      </concept>
      <concept id="2535923850359271782" name="jetbrains.mps.lang.text.structure.Line" flags="nn" index="1PaTwC">
        <child id="2535923850359271783" name="elements" index="1PaTwD" />
      </concept>
    </language>
    <language id="26b3d6d5-b99a-4ed6-83be-d2ea6f3627c2" name="jetbrains.mps.samples.fincalculator">
      <concept id="1241362555920" name="jetbrains.mps.samples.fincalculator.structure.Calculator" flags="ng" index="6YmkL">
        <child id="2094486643673280176" name="commands" index="13SN8L" />
        <child id="3521948432316187749" name="description" index="1p$NOl" />
      </concept>
      <concept id="1241362608529" name="jetbrains.mps.samples.fincalculator.structure.InputField" flags="ng" index="6Yz2K" />
      <concept id="1241362815640" name="jetbrains.mps.samples.fincalculator.structure.OutputField" flags="ng" index="6ZlIT">
        <child id="1241363046126" name="expression" index="70dZf" />
      </concept>
      <concept id="1241363083334" name="jetbrains.mps.samples.fincalculator.structure.FieldReference" flags="nn" index="70n5B">
        <reference id="1241363105304" name="field" index="70ssT" />
      </concept>
      <concept id="2369396721460470227" name="jetbrains.mps.samples.fincalculator.structure.LogicalType" flags="ng" index="2qgqwg" />
      <concept id="2369396721460470226" name="jetbrains.mps.samples.fincalculator.structure.NumericType" flags="ng" index="2qgqwh" />
      <concept id="2369396721457577845" name="jetbrains.mps.samples.fincalculator.structure.Calculation" flags="ng" index="2q_vqQ">
        <child id="2369396721457678439" name="body" index="2q_06$" />
        <child id="2369396721457836168" name="returnType" index="2qAv_b" />
      </concept>
      <concept id="2369396721457915559" name="jetbrains.mps.samples.fincalculator.structure.CalculationReference" flags="ng" index="2qAaX$">
        <reference id="2369396721457915560" name="target" index="2qAaXF" />
      </concept>
      <concept id="5982026979498910643" name="jetbrains.mps.samples.fincalculator.structure.CalculationValue" flags="ng" index="2IOoT$">
        <child id="5982026979498910644" name="initializer" index="2IOoTz" />
      </concept>
      <concept id="5982026979499062445" name="jetbrains.mps.samples.fincalculator.structure.CalculationValueReference" flags="ng" index="2IR5_U">
        <reference id="5982026979499062446" name="target" index="2IR5_T" />
      </concept>
      <concept id="5982026979499766956" name="jetbrains.mps.samples.fincalculator.structure.OutputTable" flags="ng" index="2ITD_V">
        <child id="5982026979499766957" name="dataSource" index="2ITD_U" />
      </concept>
      <concept id="4779620959590640040" name="jetbrains.mps.samples.fincalculator.structure.LogicalReference" flags="ng" index="Nfvpo">
        <reference id="4779620959590640041" name="target" index="Nfvpp" />
      </concept>
      <concept id="4779620959590639988" name="jetbrains.mps.samples.fincalculator.structure.Logical" flags="ng" index="Nfvq4" />
      <concept id="4779620959590795032" name="jetbrains.mps.samples.fincalculator.structure.SelectorReference" flags="ng" index="NfPzC">
        <reference id="4779620959590795033" name="target" index="NfPzD" />
      </concept>
      <concept id="4779620959590794892" name="jetbrains.mps.samples.fincalculator.structure.Selector" flags="ng" index="NfP_W">
        <property id="5087448708487214504" name="value_kind" index="sZ4Cd" />
        <child id="4779620959590794957" name="options" index="NfP$X" />
      </concept>
      <concept id="4779620959590794895" name="jetbrains.mps.samples.fincalculator.structure.Option" flags="ng" index="NfP_Z">
        <property id="4779620959590794898" name="value" index="NfP_y" />
      </concept>
      <concept id="2094486643673230671" name="jetbrains.mps.samples.fincalculator.structure.EmptyLine" flags="ng" index="13S77e" />
      <concept id="2094486643673358380" name="jetbrains.mps.samples.fincalculator.structure.Field" flags="ng" index="13SBMH">
        <property id="2094486643672734643" name="value_kind" index="13YcsM" />
      </concept>
      <concept id="2094486643673041390" name="jetbrains.mps.samples.fincalculator.structure.Parameter" flags="ng" index="13ZTlJ">
        <property id="2094486643673041391" name="default_value" index="13ZTlI" />
      </concept>
    </language>
  </registry>
  <node concept="6YmkL" id="i47cz03">
    <property role="TrG5h" value="Salary" />
    <node concept="13S77e" id="1Oh785uWG59" role="13SN8L" />
    <node concept="6Yz2K" id="1Oh785uY8lI" role="13SN8L">
      <property role="TrG5h" value="Design Hours" />
      <property role="13YcsM" value="1Oh785uVB3d/other" />
    </node>
    <node concept="6Yz2K" id="1Oh785uY8mm" role="13SN8L">
      <property role="TrG5h" value="Implementatiion Hours" />
      <property role="13YcsM" value="1Oh785uVB3d/other" />
    </node>
    <node concept="6Yz2K" id="1Oh785uY8nH" role="13SN8L">
      <property role="TrG5h" value="Design Rate" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="1Oh785v1JiM" role="13SN8L">
      <property role="TrG5h" value="Implementation Rate" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="Nfvq4" id="49kBZ1LqVSA" role="13SN8L">
      <property role="TrG5h" value="student" />
    </node>
    <node concept="13ZTlJ" id="1Oh785uY8p3" role="13SN8L">
      <property role="TrG5h" value="Income tax rate" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="13ZTlI" value="23" />
    </node>
    <node concept="13S77e" id="1Oh785uYgJh" role="13SN8L" />
    <node concept="6ZlIT" id="1Oh785uYgHt" role="13SN8L">
      <property role="TrG5h" value="Gross Salary" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWs3" id="1Oh785uYgHP" role="70dZf">
        <node concept="17qRlL" id="1Oh785uYgHQ" role="3uHU7w">
          <node concept="70n5B" id="23xMseUOf7D" role="3uHU7w">
            <ref role="70ssT" node="1Oh785v1JiM" resolve="Implementation Rate" />
          </node>
          <node concept="70n5B" id="1Oh785uYgHS" role="3uHU7B">
            <ref role="70ssT" node="1Oh785uY8mm" resolve="Implementatiion Hours" />
          </node>
        </node>
        <node concept="17qRlL" id="1Oh785uYgHT" role="3uHU7B">
          <node concept="70n5B" id="1Oh785uYgHU" role="3uHU7w">
            <ref role="70ssT" node="1Oh785uY8nH" resolve="Design Rate" />
          </node>
          <node concept="70n5B" id="1Oh785uYgHV" role="3uHU7B">
            <ref role="70ssT" node="1Oh785uY8lI" resolve="Design Hours" />
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="1Oh785uYgJO" role="13SN8L">
      <property role="TrG5h" value="Net Salary" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWsd" id="1Oh785uYhb8" role="70dZf">
        <node concept="1eOMI4" id="1Oh785uYhbk" role="3uHU7w">
          <node concept="17qRlL" id="1Oh785uYhbU" role="1eOMHV">
            <node concept="70n5B" id="1Oh785uYhcd" role="3uHU7w">
              <ref role="70ssT" node="1Oh785uYgHt" resolve="Gross Salary" />
            </node>
            <node concept="FJ1c_" id="3d_iy$r4kaP" role="3uHU7B">
              <node concept="70n5B" id="1Oh785uYhbv" role="3uHU7B">
                <ref role="70ssT" node="1Oh785uY8p3" resolve="Income tax rate" />
              </node>
              <node concept="1eOMI4" id="3d_iy$r4mSi" role="3uHU7w">
                <node concept="3K4zz7" id="3d_iy$r4n7H" role="1eOMHV">
                  <node concept="3cmrfG" id="3d_iy$r4n8h" role="3K4E3e">
                    <property role="3cmrfH" value="2" />
                  </node>
                  <node concept="3cmrfG" id="3d_iy$r4n8K" role="3K4GZi">
                    <property role="3cmrfH" value="1" />
                  </node>
                  <node concept="Nfvpo" id="3d_iy$r4mSD" role="3K4Cdx">
                    <ref role="Nfvpp" node="49kBZ1LqVSA" resolve="student" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="70n5B" id="1Oh785uYgKa" role="3uHU7B">
          <ref role="70ssT" node="1Oh785uYgHt" resolve="Gross Salary" />
        </node>
      </node>
    </node>
    <node concept="13S77e" id="49kBZ1L_S3p" role="13SN8L" />
    <node concept="13S77e" id="49kBZ1LA3l0" role="13SN8L" />
    <node concept="13S77e" id="49kBZ1LBCxO" role="13SN8L" />
    <node concept="13S77e" id="4qqfUlqs72k" role="13SN8L" />
    <node concept="13S77e" id="49kBZ1LBQFx" role="13SN8L" />
    <node concept="13S77e" id="1Oh785v2nYQ" role="13SN8L" />
    <node concept="13S77e" id="49kBZ1LuGPS" role="13SN8L" />
    <node concept="13S77e" id="1Oh785v07nm" role="13SN8L" />
    <node concept="1Pa9Pv" id="33wun1Dvjxk" role="1p$NOl">
      <node concept="1PaTwC" id="33wun1Dvjxl" role="1PaQFQ">
        <node concept="3oM_SD" id="33wun1Dvjxn" role="1PaTwD">
          <property role="3oM_SC" value="Calculates" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxo" role="1PaTwD">
          <property role="3oM_SC" value="gross" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxp" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxq" role="1PaTwD">
          <property role="3oM_SC" value="net" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxr" role="1PaTwD">
          <property role="3oM_SC" value="salary" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxs" role="1PaTwD">
          <property role="3oM_SC" value="from" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxt" role="1PaTwD">
          <property role="3oM_SC" value="design" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxu" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxv" role="1PaTwD">
          <property role="3oM_SC" value="implementation" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxw" role="1PaTwD">
          <property role="3oM_SC" value="hours" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxx" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxy" role="1PaTwD">
          <property role="3oM_SC" value="hourly" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjxz" role="1PaTwD">
          <property role="3oM_SC" value="rates," />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjx$" role="1PaTwD">
          <property role="3oM_SC" value="applying" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvjx_" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxA" role="1PaTwD">
          <property role="3oM_SC" value="income" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxB" role="1PaTwD">
          <property role="3oM_SC" value="tax" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxC" role="1PaTwD">
          <property role="3oM_SC" value="rate" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxD" role="1PaTwD">
          <property role="3oM_SC" value="with" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxE" role="1PaTwD">
          <property role="3oM_SC" value="a" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxF" role="1PaTwD">
          <property role="3oM_SC" value="student" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxG" role="1PaTwD">
          <property role="3oM_SC" value="tax" />
        </node>
        <node concept="3oM_SD" id="33wun1DvjxH" role="1PaTwD">
          <property role="3oM_SC" value="discount." />
        </node>
      </node>
    </node>
  </node>
  <node concept="6YmkL" id="4qqfUlqtbKd">
    <property role="TrG5h" value="Mortgage Evaluation" />
    <node concept="6Yz2K" id="4qqfUlqtfOt" role="13SN8L">
      <property role="TrG5h" value="total monthly income" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="4qqfUlqtfS9" role="13SN8L">
      <property role="TrG5h" value="total monthly spendings" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="4qqfUlqth3F" role="13SN8L">
      <property role="TrG5h" value="monthly payments towards other loans" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="NfP_W" id="4qqfUlqtglD" role="13SN8L">
      <property role="TrG5h" value="education" />
      <property role="sZ4Cd" value="1Oh785uVB3d/other" />
      <node concept="NfP_Z" id="4qqfUlqtgou" role="NfP$X">
        <property role="TrG5h" value="high school" />
        <property role="NfP_y" value="0" />
      </node>
      <node concept="NfP_Z" id="4qqfUlqtgrt" role="NfP$X">
        <property role="TrG5h" value="university" />
        <property role="NfP_y" value="1" />
      </node>
      <node concept="NfP_Z" id="4qqfUlqtgtB" role="NfP$X">
        <property role="TrG5h" value="PhD" />
        <property role="NfP_y" value="2" />
      </node>
    </node>
    <node concept="Nfvq4" id="4qqfUlqtgcD" role="13SN8L">
      <property role="TrG5h" value="other properties in possesion" />
    </node>
    <node concept="Nfvq4" id="4qqfUlqtgFx" role="13SN8L">
      <property role="TrG5h" value="retired" />
    </node>
    <node concept="Nfvq4" id="4qqfUlqtgKr" role="13SN8L">
      <property role="TrG5h" value="known history of paying back a mortgage" />
    </node>
    <node concept="6Yz2K" id="4qqfUlqtg5H" role="13SN8L">
      <property role="TrG5h" value="load amount" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="13S77e" id="23xMseUu1j4" role="13SN8L" />
    <node concept="2q_vqQ" id="23xMseUtJwq" role="13SN8L">
      <property role="TrG5h" value="isInBalance" />
      <node concept="3clFbS" id="23xMseUtJws" role="2q_06$">
        <node concept="3cpWs6" id="23xMseUu2bZ" role="3cqZAp">
          <node concept="3eOSWO" id="23xMseU$hFI" role="3cqZAk">
            <node concept="2YIFZM" id="23xMseU$K$4" role="3uHU7w">
              <ref role="37wK5l" to="npo5:23xMseU$Jzz" resolve="balanceThreashhold" />
              <ref role="1Pybhc" to="npo5:23xMseU$JuM" resolve="SimulationFunctions" />
            </node>
            <node concept="3cpWsd" id="23xMseUu2c1" role="3uHU7B">
              <node concept="3cpWsd" id="23xMseUu2c3" role="3uHU7B">
                <node concept="70n5B" id="23xMseUu2c4" role="3uHU7B">
                  <ref role="70ssT" node="4qqfUlqtfOt" resolve="total monthly income" />
                </node>
                <node concept="70n5B" id="23xMseUu2c5" role="3uHU7w">
                  <ref role="70ssT" node="4qqfUlqtfS9" resolve="total monthly spendings" />
                </node>
              </node>
              <node concept="70n5B" id="23xMseUu2c2" role="3uHU7w">
                <ref role="70ssT" node="4qqfUlqth3F" resolve="monthly payments towards other loans" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwg" id="23xMseUCfXQ" role="2qAv_b" />
    </node>
    <node concept="13S77e" id="23xMseUu1iz" role="13SN8L" />
    <node concept="2q_vqQ" id="23xMseUuFDz" role="13SN8L">
      <property role="TrG5h" value="backupValue" />
      <node concept="3clFbS" id="23xMseUuFD_" role="2q_06$">
        <node concept="3cpWs6" id="23xMseUuFJA" role="3cqZAp">
          <node concept="17qRlL" id="23xMseUuHcq" role="3cqZAk">
            <node concept="70n5B" id="23xMseUuHcO" role="3uHU7w">
              <ref role="70ssT" node="4qqfUlqtfOt" resolve="total monthly income" />
            </node>
            <node concept="3cmrfG" id="23xMseUuGLh" role="3uHU7B">
              <property role="3cmrfH" value="12" />
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="23xMseUCg14" role="2qAv_b" />
    </node>
    <node concept="13S77e" id="23xMseUuFJD" role="13SN8L" />
    <node concept="2q_vqQ" id="23xMseUuFL8" role="13SN8L">
      <property role="TrG5h" value="isRisky" />
      <node concept="3clFbS" id="23xMseUuFLa" role="2q_06$">
        <node concept="3clFbJ" id="23xMseUuGvX" role="3cqZAp">
          <node concept="3clFbS" id="23xMseUuGvZ" role="3clFbx">
            <node concept="3cpWs6" id="23xMseUuGEi" role="3cqZAp">
              <node concept="3clFbT" id="23xMseUuGES" role="3cqZAk" />
            </node>
          </node>
          <node concept="1eOMI4" id="23xMseUuGwK" role="3clFbw">
            <node concept="Nfvpo" id="23xMseUuGDZ" role="1eOMHV">
              <ref role="Nfvpp" node="4qqfUlqtgKr" resolve="known history of paying back a mortgage" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="23xMseUuFMU" role="3cqZAp">
          <node concept="3clFbC" id="23xMseUuG4z" role="3clFbw">
            <node concept="3cmrfG" id="23xMseUuG4P" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="NfPzC" id="23xMseUuFN6" role="3uHU7B">
              <ref role="NfPzD" node="4qqfUlqtglD" resolve="education" />
            </node>
          </node>
          <node concept="3clFbS" id="23xMseUuFMW" role="3clFbx">
            <node concept="3cpWs6" id="23xMseUuGg0" role="3cqZAp">
              <node concept="3clFbT" id="23xMseUuGgk" role="3cqZAk">
                <property role="3clFbU" value="true" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="23xMseUuGgY" role="3cqZAp">
          <node concept="3clFbS" id="23xMseUuGh0" role="3clFbx">
            <node concept="3cpWs6" id="23xMseUuGus" role="3cqZAp">
              <node concept="3clFbT" id="23xMseUuGuy" role="3cqZAk">
                <property role="3clFbU" value="true" />
              </node>
            </node>
          </node>
          <node concept="1Wc70l" id="23xMseUuGsO" role="3clFbw">
            <node concept="3fqX7Q" id="23xMseUuGtl" role="3uHU7w">
              <node concept="Nfvpo" id="23xMseUuGtT" role="3fr31v">
                <ref role="Nfvpp" node="4qqfUlqtgcD" resolve="other properties in possesion" />
              </node>
            </node>
            <node concept="Nfvpo" id="23xMseUuGhz" role="3uHU7B">
              <ref role="Nfvpp" node="4qqfUlqtgFx" resolve="retired" />
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="23xMseUuGFj" role="3cqZAp">
          <node concept="3clFbT" id="23xMseUuGHY" role="3cqZAk" />
        </node>
      </node>
      <node concept="2qgqwg" id="23xMseUCgh8" role="2qAv_b" />
    </node>
    <node concept="13S77e" id="23xMseUuFIT" role="13SN8L" />
    <node concept="2q_vqQ" id="23xMseUuHt8" role="13SN8L">
      <property role="TrG5h" value="accept" />
      <node concept="3clFbS" id="23xMseUuHta" role="2q_06$">
        <node concept="3clFbJ" id="23xMseUuHwf" role="3cqZAp">
          <node concept="1Wc70l" id="23xMseUuHFF" role="3clFbw">
            <node concept="3eOSWO" id="23xMseUuHXV" role="3uHU7w">
              <node concept="3cmrfG" id="23xMseUuHXY" role="3uHU7w">
                <property role="3cmrfH" value="100000" />
              </node>
              <node concept="2qAaX$" id="23xMseUuHGb" role="3uHU7B">
                <ref role="2qAaXF" node="23xMseUuFDz" resolve="backupValue" />
              </node>
            </node>
            <node concept="2qAaX$" id="23xMseUuHwr" role="3uHU7B">
              <ref role="2qAaXF" node="23xMseUtJwq" resolve="isInBalance" />
            </node>
          </node>
          <node concept="3clFbS" id="23xMseUuHwh" role="3clFbx">
            <node concept="3cpWs6" id="23xMseUuIec" role="3cqZAp">
              <node concept="3clFbT" id="23xMseUuIew" role="3cqZAk">
                <property role="3clFbU" value="true" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="23xMseUuIfc" role="3cqZAp">
          <node concept="3clFbS" id="23xMseUuIfe" role="3clFbx">
            <node concept="3cpWs6" id="23xMseUuINw" role="3cqZAp">
              <node concept="3clFbT" id="23xMseUuIO1" role="3cqZAk">
                <property role="3clFbU" value="true" />
              </node>
            </node>
          </node>
          <node concept="1Wc70l" id="23xMseUuIJZ" role="3clFbw">
            <node concept="3fqX7Q" id="23xMseUuILq" role="3uHU7w">
              <node concept="2qAaX$" id="23xMseUuIMq" role="3fr31v">
                <ref role="2qAaXF" node="23xMseUuFL8" resolve="isRisky" />
              </node>
            </node>
            <node concept="1Wc70l" id="23xMseUuIrD" role="3uHU7B">
              <node concept="3fqX7Q" id="23xMseUuIfN" role="3uHU7B">
                <node concept="2qAaX$" id="23xMseUuIgb" role="3fr31v">
                  <ref role="2qAaXF" node="23xMseUtJwq" resolve="isInBalance" />
                </node>
              </node>
              <node concept="3eOSWO" id="23xMseUuIIo" role="3uHU7w">
                <node concept="2qAaX$" id="23xMseUuIsq" role="3uHU7B">
                  <ref role="2qAaXF" node="23xMseUuFDz" resolve="backupValue" />
                </node>
                <node concept="70n5B" id="23xMseUuIJa" role="3uHU7w">
                  <ref role="70ssT" node="4qqfUlqtg5H" resolve="load amount" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="23xMseUuIP3" role="3cqZAp">
          <node concept="3clFbT" id="23xMseUuIQc" role="3cqZAk" />
        </node>
      </node>
      <node concept="2qgqwg" id="23xMseUCgjB" role="2qAv_b" />
    </node>
    <node concept="13S77e" id="23xMseUuHuZ" role="13SN8L" />
    <node concept="6ZlIT" id="23xMseUt3Xk" role="13SN8L">
      <property role="TrG5h" value="accepted" />
      <property role="13YcsM" value="23xMseUC677/logical" />
      <node concept="2qAaX$" id="23xMseUCD54" role="70dZf">
        <ref role="2qAaXF" node="23xMseUuHt8" resolve="accept" />
      </node>
    </node>
    <node concept="13S77e" id="4qqfUlqtfDn" role="13SN8L" />
    <node concept="1Pa9Pv" id="33wun1DvkpY" role="1p$NOl">
      <node concept="1PaTwC" id="33wun1DvkpZ" role="1PaQFQ">
        <node concept="3oM_SD" id="33wun1Dvkq1" role="1PaTwD">
          <property role="3oM_SC" value="Evaluates" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq2" role="1PaTwD">
          <property role="3oM_SC" value="whether" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq3" role="1PaTwD">
          <property role="3oM_SC" value="a" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq4" role="1PaTwD">
          <property role="3oM_SC" value="mortgage" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq5" role="1PaTwD">
          <property role="3oM_SC" value="application" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq6" role="1PaTwD">
          <property role="3oM_SC" value="is" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq7" role="1PaTwD">
          <property role="3oM_SC" value="accepted" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq8" role="1PaTwD">
          <property role="3oM_SC" value="based" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkq9" role="1PaTwD">
          <property role="3oM_SC" value="on" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqa" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqb" role="1PaTwD">
          <property role="3oM_SC" value="income," />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqc" role="1PaTwD">
          <property role="3oM_SC" value="spending," />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqd" role="1PaTwD">
          <property role="3oM_SC" value="existing" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqe" role="1PaTwD">
          <property role="3oM_SC" value="loan" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqf" role="1PaTwD">
          <property role="3oM_SC" value="payments," />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqg" role="1PaTwD">
          <property role="3oM_SC" value="requested" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqh" role="1PaTwD">
          <property role="3oM_SC" value="loan" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqi" role="1PaTwD">
          <property role="3oM_SC" value="amount," />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqj" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqk" role="1PaTwD">
          <property role="3oM_SC" value="applicant" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkql" role="1PaTwD">
          <property role="3oM_SC" value="risk" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvkqm" role="1PaTwD">
          <property role="3oM_SC" value="profile." />
        </node>
      </node>
    </node>
  </node>
  <node concept="6YmkL" id="4qqfUlqtbL4">
    <property role="TrG5h" value="Mortgage Simulation" />
    <node concept="6Yz2K" id="5c4rtvXS1jJ" role="13SN8L">
      <property role="TrG5h" value="Loan ammount" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="5c4rtvXS1jP" role="13SN8L">
      <property role="TrG5h" value="Interest rate" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
    </node>
    <node concept="6Yz2K" id="5c4rtvXS1jX" role="13SN8L">
      <property role="TrG5h" value="Monthly payment" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="13S77e" id="5c4rtvXSiEY" role="13SN8L" />
    <node concept="2IOoT$" id="5c4rtvXSiFr" role="13SN8L">
      <property role="TrG5h" value="result" />
      <node concept="2YIFZM" id="5c4rtvXSj9C" role="2IOoTz">
        <ref role="37wK5l" to="npo5:5c4rtvXSiRh" resolve="simulateMortgage" />
        <ref role="1Pybhc" to="npo5:23xMseU$JuM" resolve="SimulationFunctions" />
        <node concept="70n5B" id="5c4rtvXSjac" role="37wK5m">
          <ref role="70ssT" node="5c4rtvXS1jJ" resolve="Loan ammount" />
        </node>
        <node concept="70n5B" id="5c4rtvXSjbv" role="37wK5m">
          <ref role="70ssT" node="5c4rtvXS1jP" resolve="Interest rate" />
        </node>
        <node concept="70n5B" id="5c4rtvXSjcX" role="37wK5m">
          <ref role="70ssT" node="5c4rtvXS1jX" resolve="Monthly payment" />
        </node>
      </node>
    </node>
    <node concept="13S77e" id="5c4rtvXSiFF" role="13SN8L" />
    <node concept="2q_vqQ" id="5c4rtvXS_$n" role="13SN8L">
      <property role="TrG5h" value="accumulated interest" />
      <node concept="3clFbS" id="5c4rtvXS_$p" role="2q_06$">
        <node concept="3clFbJ" id="5c4rtvXS_Qi" role="3cqZAp">
          <node concept="3eOSWO" id="5c4rtvXSBJ9" role="3clFbw">
            <node concept="3cmrfG" id="5c4rtvXSBJc" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="2OqwBi" id="5c4rtvXSAfq" role="3uHU7B">
              <node concept="2IR5_U" id="5c4rtvXS_Qu" role="2Oq$k0">
                <ref role="2IR5_T" node="5c4rtvXSiFr" resolve="result" />
              </node>
              <node concept="liA8E" id="5c4rtvXSAY6" role="2OqNvi">
                <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="5c4rtvXS_Qk" role="3clFbx">
            <node concept="3cpWs6" id="5c4rtvXSBWs" role="3cqZAp">
              <node concept="2YIFZM" id="5c4rtvXSGwG" role="3cqZAk">
                <ref role="37wK5l" to="wyt6:~Math.round(double)" resolve="round" />
                <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
                <node concept="2OqwBi" id="5c4rtvXSCkm" role="37wK5m">
                  <node concept="2OqwBi" id="5c4rtvXSBWw" role="2Oq$k0">
                    <node concept="2IR5_U" id="5c4rtvXSBWx" role="2Oq$k0">
                      <ref role="2IR5_T" node="5c4rtvXSiFr" resolve="result" />
                    </node>
                    <node concept="liA8E" id="5c4rtvXSBWy" role="2OqNvi">
                      <ref role="37wK5l" to="33ny:~List.get(int)" resolve="get" />
                      <node concept="3cpWsd" id="5c4rtvXSBWz" role="37wK5m">
                        <node concept="3cmrfG" id="5c4rtvXSBW$" role="3uHU7w">
                          <property role="3cmrfH" value="1" />
                        </node>
                        <node concept="2OqwBi" id="5c4rtvXSBW_" role="3uHU7B">
                          <node concept="2IR5_U" id="5c4rtvXSBWA" role="2Oq$k0">
                            <ref role="2IR5_T" node="5c4rtvXSiFr" resolve="result" />
                          </node>
                          <node concept="liA8E" id="5c4rtvXSBWB" role="2OqNvi">
                            <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="2OwXpG" id="5c4rtvXSCJU" role="2OqNvi">
                    <ref role="2Oxat5" to="npo5:5c4rtvXSfpx" resolve="accumulatedInterest" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="9aQIb" id="5c4rtvXSD6p" role="9aQIa">
            <node concept="3clFbS" id="5c4rtvXSD6q" role="9aQI4">
              <node concept="3cpWs6" id="5c4rtvXSDmm" role="3cqZAp">
                <node concept="3cmrfG" id="5c4rtvXSDJc" role="3cqZAk">
                  <property role="3cmrfH" value="0" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="5c4rtvXS_Q4" role="2qAv_b" />
    </node>
    <node concept="6ZlIT" id="5c4rtvXSiF9" role="13SN8L">
      <property role="TrG5h" value="Number of months" />
      <property role="13YcsM" value="1Oh785uVB3d/numeric" />
      <node concept="2OqwBi" id="5c4rtvXSjuq" role="70dZf">
        <node concept="2IR5_U" id="5c4rtvXSjdL" role="2Oq$k0">
          <ref role="2IR5_T" node="5c4rtvXSiFr" resolve="result" />
        </node>
        <node concept="liA8E" id="5c4rtvXSkdD" role="2OqNvi">
          <ref role="37wK5l" to="33ny:~List.size()" resolve="size" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="5c4rtvXSygq" role="13SN8L">
      <property role="TrG5h" value="Accumulated interest" />
      <property role="13YcsM" value="1Oh785uVB3d/numeric" />
      <node concept="2qAaX$" id="5c4rtvXSE9R" role="70dZf">
        <ref role="2qAaXF" node="5c4rtvXS_$n" resolve="accumulated interest" />
      </node>
    </node>
    <node concept="2ITD_V" id="5c4rtvXT5IU" role="13SN8L">
      <property role="TrG5h" value="Overview" />
      <node concept="2ShNRf" id="5c4rtvXTz77" role="2ITD_U">
        <node concept="1pGfFk" id="5c4rtvXTzch" role="2ShVmc">
          <property role="373rjd" value="true" />
          <ref role="37wK5l" to="npo5:5c4rtvXTaqD" resolve="SimulationFunctions.MortgageDataWrapper" />
          <node concept="2IR5_U" id="5c4rtvXTzcv" role="37wK5m">
            <ref role="2IR5_T" node="5c4rtvXSiFr" resolve="result" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1Pa9Pv" id="33wun1DvliB" role="1p$NOl">
      <node concept="1PaTwC" id="33wun1DvliC" role="1PaQFQ">
        <node concept="3oM_SD" id="33wun1DvliE" role="1PaTwD">
          <property role="3oM_SC" value="Simulates" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliF" role="1PaTwD">
          <property role="3oM_SC" value="mortgage" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliG" role="1PaTwD">
          <property role="3oM_SC" value="repayment" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliH" role="1PaTwD">
          <property role="3oM_SC" value="over" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliI" role="1PaTwD">
          <property role="3oM_SC" value="time" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliJ" role="1PaTwD">
          <property role="3oM_SC" value="from" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliK" role="1PaTwD">
          <property role="3oM_SC" value="loan" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliL" role="1PaTwD">
          <property role="3oM_SC" value="amount," />
        </node>
        <node concept="3oM_SD" id="33wun1DvliM" role="1PaTwD">
          <property role="3oM_SC" value="interest" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliN" role="1PaTwD">
          <property role="3oM_SC" value="rate," />
        </node>
        <node concept="3oM_SD" id="33wun1DvliO" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliP" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliQ" role="1PaTwD">
          <property role="3oM_SC" value="payment," />
        </node>
        <node concept="3oM_SD" id="33wun1DvliR" role="1PaTwD">
          <property role="3oM_SC" value="reporting" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliS" role="1PaTwD">
          <property role="3oM_SC" value="repayment" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliT" role="1PaTwD">
          <property role="3oM_SC" value="duration," />
        </node>
        <node concept="3oM_SD" id="33wun1DvliU" role="1PaTwD">
          <property role="3oM_SC" value="accumulated" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliV" role="1PaTwD">
          <property role="3oM_SC" value="interest," />
        </node>
        <node concept="3oM_SD" id="33wun1DvliW" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliX" role="1PaTwD">
          <property role="3oM_SC" value="a" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliY" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="33wun1DvliZ" role="1PaTwD">
          <property role="3oM_SC" value="overview" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvlj0" role="1PaTwD">
          <property role="3oM_SC" value="table." />
        </node>
      </node>
    </node>
  </node>
  <node concept="6YmkL" id="4qqfUlqtfyV">
    <property role="TrG5h" value="Tax Form" />
    <node concept="6Yz2K" id="23xMseUOoCX" role="13SN8L">
      <property role="TrG5h" value="Gross income from employment" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="23xMseUOoD5" role="13SN8L">
      <property role="TrG5h" value="Gross income from renting out" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="23xMseUOoDE" role="13SN8L">
      <property role="TrG5h" value="Capital gains" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="23xMseUOoGN" role="13SN8L">
      <property role="TrG5h" value="Capital loss in previous year" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="23xMseUOpx8" role="13SN8L">
      <property role="TrG5h" value="Paid towards taxes" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="13S77e" id="5c4rtvXL$SV" role="13SN8L" />
    <node concept="NfP_W" id="23xMseUOoM5" role="13SN8L">
      <property role="TrG5h" value="Level of disability" />
      <property role="sZ4Cd" value="1Oh785uUtIQ/amount" />
      <node concept="NfP_Z" id="23xMseUOoOk" role="NfP$X">
        <property role="TrG5h" value="None" />
        <property role="NfP_y" value="20" />
      </node>
      <node concept="NfP_Z" id="23xMseUOoQb" role="NfP$X">
        <property role="TrG5h" value="Light" />
        <property role="NfP_y" value="50" />
      </node>
      <node concept="NfP_Z" id="23xMseUOoSl" role="NfP$X">
        <property role="TrG5h" value="Modest" />
        <property role="NfP_y" value="70" />
      </node>
      <node concept="NfP_Z" id="23xMseUOoYj" role="NfP$X">
        <property role="TrG5h" value="High" />
        <property role="NfP_y" value="100" />
      </node>
    </node>
    <node concept="13S77e" id="5c4rtvXLMic" role="13SN8L" />
    <node concept="NfP_W" id="23xMseUOp04" role="13SN8L">
      <property role="TrG5h" value="Number of children" />
      <property role="sZ4Cd" value="1Oh785uUtIQ/amount" />
      <node concept="NfP_Z" id="23xMseUOp3r" role="NfP$X">
        <property role="TrG5h" value="0" />
        <property role="NfP_y" value="0" />
      </node>
      <node concept="NfP_Z" id="23xMseUOp4I" role="NfP$X">
        <property role="TrG5h" value="1" />
        <property role="NfP_y" value="15" />
      </node>
      <node concept="NfP_Z" id="23xMseUOp62" role="NfP$X">
        <property role="TrG5h" value="2" />
        <property role="NfP_y" value="30" />
      </node>
      <node concept="NfP_Z" id="23xMseUOp7n" role="NfP$X">
        <property role="TrG5h" value="3 or more" />
        <property role="NfP_y" value="50" />
      </node>
    </node>
    <node concept="13S77e" id="23xMseUOpt0" role="13SN8L" />
    <node concept="6ZlIT" id="23xMseUOpTe" role="13SN8L">
      <property role="TrG5h" value="Taxable income" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="2qAaX$" id="23xMseUPxn8" role="70dZf">
        <ref role="2qAaXF" node="23xMseUPwk6" resolve="calculateNonNegativeIncome" />
      </node>
    </node>
    <node concept="6ZlIT" id="23xMseUOq$G" role="13SN8L">
      <property role="TrG5h" value="Taxable capital income" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="2YIFZM" id="23xMseUOqEd" role="70dZf">
        <ref role="37wK5l" to="wyt6:~Math.max(double,double)" resolve="max" />
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <node concept="3cpWsd" id="23xMseUOqST" role="37wK5m">
          <node concept="70n5B" id="23xMseUOqTD" role="3uHU7w">
            <ref role="70ssT" node="23xMseUOoGN" resolve="Capital loss in previous year" />
          </node>
          <node concept="70n5B" id="23xMseUOqEL" role="3uHU7B">
            <ref role="70ssT" node="23xMseUOoDE" resolve="Capital gains" />
          </node>
        </node>
        <node concept="3cmrfG" id="23xMseUOrr_" role="37wK5m">
          <property role="3cmrfH" value="0" />
        </node>
      </node>
    </node>
    <node concept="13S77e" id="5c4rtvXRZ_w" role="13SN8L" />
    <node concept="NfP_W" id="23xMseUOpi2" role="13SN8L">
      <property role="TrG5h" value="Living area" />
      <property role="sZ4Cd" value="1Oh785uUtIR/percent" />
      <node concept="NfP_Z" id="23xMseUOplc" role="NfP$X">
        <property role="TrG5h" value="City" />
        <property role="NfP_y" value="3" />
      </node>
      <node concept="NfP_Z" id="23xMseUOpnK" role="NfP$X">
        <property role="TrG5h" value="Town" />
        <property role="NfP_y" value="2" />
      </node>
      <node concept="NfP_Z" id="23xMseUOpp4" role="NfP$X">
        <property role="TrG5h" value="Rural" />
        <property role="NfP_y" value="1" />
      </node>
    </node>
    <node concept="2IOoT$" id="5c4rtvXQ2VL" role="13SN8L">
      <property role="TrG5h" value="base tax rate" />
      <node concept="3cmrfG" id="5c4rtvXQ3fU" role="2IOoTz">
        <property role="3cmrfH" value="15" />
      </node>
    </node>
    <node concept="6ZlIT" id="5c4rtvXRR1k" role="13SN8L">
      <property role="TrG5h" value="Base tax" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <node concept="2IR5_U" id="5c4rtvXRR45" role="70dZf">
        <ref role="2IR5_T" node="5c4rtvXQ2VL" resolve="base tax rate" />
      </node>
    </node>
    <node concept="13ZTlJ" id="23xMseUOpaO" role="13SN8L">
      <property role="TrG5h" value="Church tax rate increment" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="13ZTlI" value="0" />
    </node>
    <node concept="6ZlIT" id="23xMseUOqf$" role="13SN8L">
      <property role="TrG5h" value="Applied tax rate" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <node concept="3cpWs3" id="5c4rtvXRT3C" role="70dZf">
        <node concept="70n5B" id="5c4rtvXRT8r" role="3uHU7w">
          <ref role="70ssT" node="23xMseUOpaO" resolve="Church tax rate increment" />
        </node>
        <node concept="3cpWs3" id="23xMseUOqwG" role="3uHU7B">
          <node concept="2IR5_U" id="5c4rtvXQrcZ" role="3uHU7B">
            <ref role="2IR5_T" node="5c4rtvXQ2VL" resolve="base tax rate" />
          </node>
          <node concept="NfPzC" id="23xMseUOqxj" role="3uHU7w">
            <ref role="NfPzD" node="23xMseUOpi2" resolve="Living area" />
          </node>
        </node>
      </node>
    </node>
    <node concept="13S77e" id="5c4rtvXRZ3I" role="13SN8L" />
    <node concept="2q_vqQ" id="23xMseUPwk6" role="13SN8L">
      <property role="TrG5h" value="calculateNonNegativeIncome" />
      <node concept="3clFbS" id="23xMseUPwk8" role="2q_06$">
        <node concept="3cpWs8" id="23xMseUPwNf" role="3cqZAp">
          <node concept="3cpWsn" id="23xMseUPwNi" role="3cpWs9">
            <property role="TrG5h" value="v" />
            <node concept="10P55v" id="23xMseUPwNe" role="1tU5fm" />
            <node concept="3cpWsd" id="23xMseUPwNy" role="33vP2m">
              <node concept="NfPzC" id="23xMseUPwNz" role="3uHU7w">
                <ref role="NfPzD" node="23xMseUOp04" resolve="Number of children" />
              </node>
              <node concept="3cpWsd" id="23xMseUPwN$" role="3uHU7B">
                <node concept="70n5B" id="23xMseUPwN_" role="3uHU7B">
                  <ref role="70ssT" node="23xMseUOoCX" resolve="Gross income from employment" />
                </node>
                <node concept="NfPzC" id="23xMseUPwNA" role="3uHU7w">
                  <ref role="NfPzD" node="23xMseUOoM5" resolve="Level of disability" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="23xMseUPwOi" role="3cqZAp">
          <node concept="3clFbS" id="23xMseUPwOk" role="3clFbx">
            <node concept="3clFbF" id="23xMseUPxlf" role="3cqZAp">
              <node concept="37vLTI" id="23xMseUPxlu" role="3clFbG">
                <node concept="3cmrfG" id="23xMseUPxlD" role="37vLTx">
                  <property role="3cmrfH" value="0" />
                </node>
                <node concept="37vLTw" id="23xMseUPxld" role="37vLTJ">
                  <ref role="3cqZAo" node="23xMseUPwNi" resolve="v" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3eOVzh" id="23xMseUPx67" role="3clFbw">
            <node concept="3cmrfG" id="23xMseUPx6a" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="37vLTw" id="23xMseUPwOD" role="3uHU7B">
              <ref role="3cqZAo" node="23xMseUPwNi" resolve="v" />
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="23xMseUPxmf" role="3cqZAp">
          <node concept="37vLTw" id="5c4rtvXROVX" role="3cqZAk">
            <ref role="3cqZAo" node="23xMseUPwNi" resolve="v" />
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="23xMseUPwqr" role="2qAv_b" />
    </node>
    <node concept="13S77e" id="23xMseUPwqD" role="13SN8L" />
    <node concept="6ZlIT" id="23xMseUOpuA" role="13SN8L">
      <property role="TrG5h" value="Income tax" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="17qRlL" id="23xMseUOpR8" role="70dZf">
        <node concept="1eOMI4" id="23xMseUOsbW" role="3uHU7B">
          <node concept="3cpWs3" id="23xMseUOsfG" role="1eOMHV">
            <node concept="70n5B" id="23xMseUOsgD" role="3uHU7w">
              <ref role="70ssT" node="23xMseUOoD5" resolve="Gross income from renting out" />
            </node>
            <node concept="3cpWs3" id="23xMseUOsdC" role="3uHU7B">
              <node concept="70n5B" id="23xMseUOsen" role="3uHU7B">
                <ref role="70ssT" node="23xMseUOpTe" resolve="Taxable income" />
              </node>
              <node concept="70n5B" id="23xMseUOpD9" role="3uHU7w">
                <ref role="70ssT" node="23xMseUOq$G" resolve="Taxable capital income" />
              </node>
            </node>
          </node>
        </node>
        <node concept="70n5B" id="23xMseUOsje" role="3uHU7w">
          <ref role="70ssT" node="23xMseUOqf$" resolve="Applied tax rate" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="23xMseUOsNA" role="13SN8L">
      <property role="TrG5h" value="Tax balance to pay" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWsd" id="23xMseUOtbX" role="70dZf">
        <node concept="70n5B" id="23xMseUOtc$" role="3uHU7w">
          <ref role="70ssT" node="23xMseUOpx8" resolve="Paid towards taxes" />
        </node>
        <node concept="70n5B" id="23xMseUOsXZ" role="3uHU7B">
          <ref role="70ssT" node="23xMseUOpuA" resolve="Income tax" />
        </node>
      </node>
    </node>
    <node concept="1Pa9Pv" id="33wun1Dvmc$" role="1p$NOl">
      <node concept="1PaTwC" id="33wun1Dvmc_" role="1PaQFQ">
        <node concept="3oM_SD" id="33wun1DvmcB" role="1PaTwD">
          <property role="3oM_SC" value="Computes" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcC" role="1PaTwD">
          <property role="3oM_SC" value="taxable" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcD" role="1PaTwD">
          <property role="3oM_SC" value="employment" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcE" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcF" role="1PaTwD">
          <property role="3oM_SC" value="capital" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcG" role="1PaTwD">
          <property role="3oM_SC" value="income," />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcH" role="1PaTwD">
          <property role="3oM_SC" value="applies" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcI" role="1PaTwD">
          <property role="3oM_SC" value="deductions" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcJ" role="1PaTwD">
          <property role="3oM_SC" value="for" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcK" role="1PaTwD">
          <property role="3oM_SC" value="disability" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcL" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcM" role="1PaTwD">
          <property role="3oM_SC" value="children" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcN" role="1PaTwD">
          <property role="3oM_SC" value="along" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcO" role="1PaTwD">
          <property role="3oM_SC" value="with" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcP" role="1PaTwD">
          <property role="3oM_SC" value="location" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcQ" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcR" role="1PaTwD">
          <property role="3oM_SC" value="church" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcS" role="1PaTwD">
          <property role="3oM_SC" value="tax" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcT" role="1PaTwD">
          <property role="3oM_SC" value="rates," />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcU" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcV" role="1PaTwD">
          <property role="3oM_SC" value="determines" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcW" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcX" role="1PaTwD">
          <property role="3oM_SC" value="final" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcY" role="1PaTwD">
          <property role="3oM_SC" value="tax" />
        </node>
        <node concept="3oM_SD" id="33wun1DvmcZ" role="1PaTwD">
          <property role="3oM_SC" value="balance" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvmd0" role="1PaTwD">
          <property role="3oM_SC" value="due." />
        </node>
      </node>
    </node>
  </node>
  <node concept="6YmkL" id="4qqfUlqtf$d">
    <property role="TrG5h" value="Simple Investment" />
    <node concept="6Yz2K" id="4qqfUlqthek" role="13SN8L">
      <property role="TrG5h" value="Downpayment" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="4qqfUlqthgW" role="13SN8L">
      <property role="TrG5h" value="Monthly payment" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
    </node>
    <node concept="6Yz2K" id="4qqfUlqthm8" role="13SN8L">
      <property role="TrG5h" value="Length of the investment" />
      <property role="13YcsM" value="1Oh785uVB3d/other" />
    </node>
    <node concept="13S77e" id="4qqfUlqtjuu" role="13SN8L" />
    <node concept="13ZTlJ" id="4qqfUlqthrL" role="13SN8L">
      <property role="TrG5h" value="Initial fee" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="13ZTlI" value="0" />
    </node>
    <node concept="13ZTlJ" id="4qqfUlqthvK" role="13SN8L">
      <property role="TrG5h" value="Monthly fee" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="13ZTlI" value="0" />
    </node>
    <node concept="13ZTlJ" id="4qqfUlqth$c" role="13SN8L">
      <property role="TrG5h" value="Inflation" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="13ZTlI" value="3" />
    </node>
    <node concept="13ZTlJ" id="4qqfUlqthAY" role="13SN8L">
      <property role="TrG5h" value="Interest" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="13ZTlI" value="5" />
    </node>
    <node concept="13S77e" id="4qqfUlqtjvn" role="13SN8L" />
    <node concept="6ZlIT" id="4qqfUlqthF3" role="13SN8L">
      <property role="TrG5h" value="Nominal profit" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="2YIFZM" id="23xMseUOl41" role="70dZf">
        <ref role="37wK5l" to="npo5:23xMseUOgsh" resolve="compoundInterest" />
        <ref role="1Pybhc" to="npo5:23xMseU$JuM" resolve="SimulationFunctions" />
        <node concept="3cpWsd" id="23xMseUOlhz" role="37wK5m">
          <node concept="70n5B" id="23xMseUOlhU" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthrL" resolve="Initial fee" />
          </node>
          <node concept="70n5B" id="23xMseUOl4e" role="3uHU7B">
            <ref role="70ssT" node="4qqfUlqthek" resolve="Downpayment" />
          </node>
        </node>
        <node concept="3cpWsd" id="23xMseUOljy" role="37wK5m">
          <node concept="70n5B" id="23xMseUOlk8" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthvK" resolve="Monthly fee" />
          </node>
          <node concept="70n5B" id="23xMseUOliQ" role="3uHU7B">
            <ref role="70ssT" node="4qqfUlqthgW" resolve="Monthly payment" />
          </node>
        </node>
        <node concept="70n5B" id="23xMseUOll_" role="37wK5m">
          <ref role="70ssT" node="4qqfUlqthm8" resolve="Length of the investment" />
        </node>
        <node concept="70n5B" id="23xMseUOlvR" role="37wK5m">
          <ref role="70ssT" node="4qqfUlqthAY" resolve="Interest" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="4qqfUlqthPj" role="13SN8L">
      <property role="TrG5h" value="Nominal amount" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWs3" id="4qqfUlqti$C" role="70dZf">
        <node concept="17qRlL" id="4qqfUlqtj7t" role="3uHU7w">
          <node concept="70n5B" id="4qqfUlqtjmI" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthm8" resolve="Length of the investment" />
          </node>
          <node concept="1eOMI4" id="4qqfUlqti_t" role="3uHU7B">
            <node concept="3cpWsd" id="4qqfUlqtiB_" role="1eOMHV">
              <node concept="70n5B" id="4qqfUlqtiCs" role="3uHU7w">
                <ref role="70ssT" node="4qqfUlqthvK" resolve="Monthly fee" />
              </node>
              <node concept="70n5B" id="4qqfUlqtiAc" role="3uHU7B">
                <ref role="70ssT" node="4qqfUlqthgW" resolve="Monthly payment" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWsd" id="4qqfUlqtiDZ" role="3uHU7B">
          <node concept="70n5B" id="4qqfUlqtiF4" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthrL" resolve="Initial fee" />
          </node>
          <node concept="3cpWs3" id="4qqfUlqtikK" role="3uHU7B">
            <node concept="70n5B" id="4qqfUlqthSW" role="3uHU7B">
              <ref role="70ssT" node="4qqfUlqthF3" resolve="Nominal profit" />
            </node>
            <node concept="70n5B" id="4qqfUlqtiln" role="3uHU7w">
              <ref role="70ssT" node="4qqfUlqthek" resolve="Downpayment" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="4qqfUlqthMg" role="13SN8L">
      <property role="TrG5h" value="Real profit" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWsd" id="23xMseUOmWn" role="70dZf">
        <node concept="17qRlL" id="23xMseUOmZR" role="3uHU7w">
          <node concept="70n5B" id="23xMseUOn0L" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthm8" resolve="Length of the investment" />
          </node>
          <node concept="17qRlL" id="23xMseUOmYc" role="3uHU7B">
            <node concept="70n5B" id="23xMseUOmWY" role="3uHU7B">
              <ref role="70ssT" node="4qqfUlqthPj" resolve="Nominal amount" />
            </node>
            <node concept="70n5B" id="23xMseUOmYS" role="3uHU7w">
              <ref role="70ssT" node="4qqfUlqth$c" resolve="Inflation" />
            </node>
          </node>
        </node>
        <node concept="70n5B" id="23xMseUOmIo" role="3uHU7B">
          <ref role="70ssT" node="4qqfUlqthF3" resolve="Nominal profit" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="4qqfUlqtjpe" role="13SN8L">
      <property role="TrG5h" value="Real amount" />
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <node concept="3cpWsd" id="4qqfUlqtjtj" role="70dZf">
        <node concept="70n5B" id="4qqfUlqtjse" role="3uHU7B">
          <ref role="70ssT" node="4qqfUlqthPj" resolve="Nominal amount" />
        </node>
        <node concept="17qRlL" id="23xMseUOnhY" role="3uHU7w">
          <node concept="70n5B" id="23xMseUOnjj" role="3uHU7w">
            <ref role="70ssT" node="4qqfUlqthm8" resolve="Length of the investment" />
          </node>
          <node concept="17qRlL" id="23xMseUOnfV" role="3uHU7B">
            <node concept="70n5B" id="23xMseUOn2f" role="3uHU7B">
              <ref role="70ssT" node="4qqfUlqthPj" resolve="Nominal amount" />
            </node>
            <node concept="70n5B" id="23xMseUOnh2" role="3uHU7w">
              <ref role="70ssT" node="4qqfUlqth$c" resolve="Inflation" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="1Pa9Pv" id="33wun1Dvneo" role="1p$NOl">
      <node concept="1PaTwC" id="33wun1Dvnep" role="1PaQFQ">
        <node concept="3oM_SD" id="33wun1Dvner" role="1PaTwD">
          <property role="3oM_SC" value="Estimates" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnes" role="1PaTwD">
          <property role="3oM_SC" value="nominal" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnet" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvneu" role="1PaTwD">
          <property role="3oM_SC" value="inflation-adjusted" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnev" role="1PaTwD">
          <property role="3oM_SC" value="investment" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnew" role="1PaTwD">
          <property role="3oM_SC" value="profit" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnex" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvney" role="1PaTwD">
          <property role="3oM_SC" value="total" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvnez" role="1PaTwD">
          <property role="3oM_SC" value="amount" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvne$" role="1PaTwD">
          <property role="3oM_SC" value="from" />
        </node>
        <node concept="3oM_SD" id="33wun1Dvne_" role="1PaTwD">
          <property role="3oM_SC" value="initial" />
        </node>
        <node concept="3oM_SD" id="33wun1DvneA" role="1PaTwD">
          <property role="3oM_SC" value="downpayment," />
        </node>
        <node concept="3oM_SD" id="33wun1DvneB" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="33wun1DvneC" role="1PaTwD">
          <property role="3oM_SC" value="contributions," />
        </node>
        <node concept="3oM_SD" id="33wun1DvneD" role="1PaTwD">
          <property role="3oM_SC" value="fees," />
        </node>
        <node concept="3oM_SD" id="33wun1DvneE" role="1PaTwD">
          <property role="3oM_SC" value="interest" />
        </node>
        <node concept="3oM_SD" id="33wun1DvneF" role="1PaTwD">
          <property role="3oM_SC" value="rate," />
        </node>
        <node concept="3oM_SD" id="33wun1DvneG" role="1PaTwD">
          <property role="3oM_SC" value="inflation," />
        </node>
        <node concept="3oM_SD" id="33wun1DvneH" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="33wun1DvneI" role="1PaTwD">
          <property role="3oM_SC" value="investment" />
        </node>
        <node concept="3oM_SD" id="33wun1DvneJ" role="1PaTwD">
          <property role="3oM_SC" value="duration." />
        </node>
      </node>
    </node>
  </node>
  <node concept="6YmkL" id="2pv81DOrple">
    <property role="TrG5h" value="Pension Plan" />
    <node concept="13ZTlJ" id="2pv81DOrplf" role="13SN8L">
      <property role="13ZTlI" value="35" />
      <property role="13YcsM" value="1Oh785uVB3d/numeric" />
      <property role="TrG5h" value="Current age" />
    </node>
    <node concept="13ZTlJ" id="2pv81DOrplg" role="13SN8L">
      <property role="13ZTlI" value="65" />
      <property role="13YcsM" value="1Oh785uVB3d/numeric" />
      <property role="TrG5h" value="Retirement age" />
    </node>
    <node concept="13ZTlJ" id="2pv81DOrplh" role="13SN8L">
      <property role="13ZTlI" value="20" />
      <property role="13YcsM" value="1Oh785uVB3d/numeric" />
      <property role="TrG5h" value="Years in retirement" />
    </node>
    <node concept="13S77e" id="2pv81DOrpli" role="13SN8L" />
    <node concept="6Yz2K" id="2pv81DOrplj" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Already saved" />
    </node>
    <node concept="6Yz2K" id="2pv81DOrplk" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Monthly contribution" />
    </node>
    <node concept="6Yz2K" id="2pv81DOrpll" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Current net salary" />
    </node>
    <node concept="6Yz2K" id="2pv81DOrplm" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Desired monthly pension" />
    </node>
    <node concept="13S77e" id="2pv81DOrpln" role="13SN8L" />
    <node concept="13ZTlJ" id="2pv81DOrplo" role="13SN8L">
      <property role="13ZTlI" value="5" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="TrG5h" value="Return before retirement" />
    </node>
    <node concept="13ZTlJ" id="2pv81DOrplp" role="13SN8L">
      <property role="13ZTlI" value="3" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="TrG5h" value="Return after retirement" />
    </node>
    <node concept="13ZTlJ" id="2pv81DOrplq" role="13SN8L">
      <property role="13ZTlI" value="3" />
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="TrG5h" value="Inflation" />
    </node>
    <node concept="2q_vqQ" id="2pv81DOrplr" role="13SN8L">
      <property role="TrG5h" value="Months until retirement" />
      <node concept="3clFbS" id="2pv81DOrpls" role="2q_06$">
        <node concept="3clFbJ" id="VVACfMYPbx" role="3cqZAp">
          <node concept="3eOVzh" id="VVACfMYPby" role="3clFbw">
            <node concept="70n5B" id="VVACfMYPbz" role="3uHU7B">
              <ref role="70ssT" node="2pv81DOrplg" resolve="Retirement age" />
            </node>
            <node concept="70n5B" id="VVACfMYPb$" role="3uHU7w">
              <ref role="70ssT" node="2pv81DOrplf" resolve="Current age" />
            </node>
          </node>
          <node concept="3clFbS" id="VVACfMYPb_" role="3clFbx">
            <node concept="3cpWs6" id="VVACfMYPbA" role="3cqZAp">
              <node concept="10M0yZ" id="VVACfMYPbB" role="3cqZAk">
                <ref role="1PxDUh" to="wyt6:~Double" resolve="Double" />
                <ref role="3cqZAo" to="wyt6:~Double.NaN" resolve="NaN" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2pv81DOrplt" role="3cqZAp">
          <node concept="17qRlL" id="VVACfMYR7Y" role="3cqZAk">
            <node concept="1eOMI4" id="VVACfMYR7Z" role="3uHU7B">
              <node concept="3cpWsd" id="VVACfMYR80" role="1eOMHV">
                <node concept="70n5B" id="VVACfMYR81" role="3uHU7B">
                  <ref role="70ssT" node="2pv81DOrplg" resolve="Retirement age" />
                </node>
                <node concept="70n5B" id="VVACfMYR82" role="3uHU7w">
                  <ref role="70ssT" node="2pv81DOrplf" resolve="Current age" />
                </node>
              </node>
            </node>
            <node concept="3cmrfG" id="VVACfMYR83" role="3uHU7w">
              <property role="3cmrfH" value="12" />
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrplA" role="2qAv_b" />
    </node>
    <node concept="2IOoT$" id="2pv81DOrplB" role="13SN8L">
      <property role="TrG5h" value="Monthly return before retirement" />
      <node concept="FJ1c_" id="2pv81DOrplC" role="2IOoTz">
        <node concept="70n5B" id="2pv81DOrplD" role="3uHU7B">
          <ref role="70ssT" node="2pv81DOrplo" resolve="Return before retirement" />
        </node>
        <node concept="3cmrfG" id="2pv81DOrplE" role="3uHU7w">
          <property role="3cmrfH" value="12" />
        </node>
      </node>
    </node>
    <node concept="2IOoT$" id="2pv81DOrplF" role="13SN8L">
      <property role="TrG5h" value="Growth factor" />
      <node concept="2YIFZM" id="2pv81DOrplG" role="2IOoTz">
        <ref role="37wK5l" to="wyt6:~Math.pow(double,double)" resolve="pow" />
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <node concept="3cpWs3" id="2pv81DOrplH" role="37wK5m">
          <node concept="3cmrfG" id="2pv81DOrplI" role="3uHU7B">
            <property role="3cmrfH" value="1" />
          </node>
          <node concept="2IR5_U" id="2pv81DOrplJ" role="3uHU7w">
            <ref role="2IR5_T" node="2pv81DOrplB" resolve="Monthly return before retirement" />
          </node>
        </node>
        <node concept="2qAaX$" id="2pv81DOrplK" role="37wK5m">
          <ref role="2qAaXF" node="2pv81DOrplr" resolve="Months until retirement" />
        </node>
      </node>
    </node>
    <node concept="2q_vqQ" id="2pv81DOrplL" role="13SN8L">
      <property role="TrG5h" value="Fund at retirement" />
      <node concept="3clFbS" id="2pv81DOrplM" role="2q_06$">
        <node concept="3cpWs8" id="2pv81DOrplN" role="3cqZAp">
          <node concept="3cpWsn" id="2pv81DOrplO" role="3cpWs9">
            <property role="OYnhT" value="local variable" />
            <property role="TrG5h" value="i" />
            <node concept="2IR5_U" id="2pv81DOrplP" role="33vP2m">
              <ref role="2IR5_T" node="2pv81DOrplB" resolve="Monthly return before retirement" />
            </node>
            <node concept="10P55v" id="2pv81DOrplQ" role="1tU5fm" />
          </node>
        </node>
        <node concept="3clFbJ" id="2pv81DOrplR" role="3cqZAp">
          <node concept="3eOVzh" id="2pv81DOrplS" role="3clFbw">
            <node concept="2YIFZM" id="2pv81DOrplT" role="3uHU7B">
              <ref role="37wK5l" to="wyt6:~Math.abs(double)" resolve="abs" />
              <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
              <node concept="37vLTw" id="2pv81DOrplU" role="37wK5m">
                <ref role="3cqZAo" node="2pv81DOrplO" resolve="i" />
              </node>
            </node>
            <node concept="3b6qkQ" id="2pv81DOrplV" role="3uHU7w">
              <property role="$nhwW" value="0.000000000001" />
            </node>
          </node>
          <node concept="3clFbS" id="2pv81DOrplW" role="3clFbx">
            <node concept="3cpWs6" id="2pv81DOrplX" role="3cqZAp">
              <node concept="3cpWs3" id="2pv81DOrplY" role="3cqZAk">
                <node concept="70n5B" id="2pv81DOrplZ" role="3uHU7B">
                  <ref role="70ssT" node="2pv81DOrplj" resolve="Already saved" />
                </node>
                <node concept="17qRlL" id="2pv81DOrpm0" role="3uHU7w">
                  <node concept="70n5B" id="2pv81DOrpm1" role="3uHU7B">
                    <ref role="70ssT" node="2pv81DOrplk" resolve="Monthly contribution" />
                  </node>
                  <node concept="2qAaX$" id="2pv81DOrpm2" role="3uHU7w">
                    <ref role="2qAaXF" node="2pv81DOrplr" resolve="Months until retirement" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2pv81DOrpm3" role="3cqZAp">
          <node concept="3cpWs3" id="2pv81DOrpm4" role="3cqZAk">
            <node concept="17qRlL" id="2pv81DOrpm5" role="3uHU7B">
              <node concept="70n5B" id="2pv81DOrpm6" role="3uHU7B">
                <ref role="70ssT" node="2pv81DOrplj" resolve="Already saved" />
              </node>
              <node concept="2IR5_U" id="2pv81DOrpm7" role="3uHU7w">
                <ref role="2IR5_T" node="2pv81DOrplF" resolve="Growth factor" />
              </node>
            </node>
            <node concept="FJ1c_" id="2pv81DOrpm8" role="3uHU7w">
              <node concept="17qRlL" id="2pv81DOrpm9" role="3uHU7B">
                <node concept="70n5B" id="2pv81DOrpma" role="3uHU7B">
                  <ref role="70ssT" node="2pv81DOrplk" resolve="Monthly contribution" />
                </node>
                <node concept="1eOMI4" id="2pv81DOrpmb" role="3uHU7w">
                  <node concept="3cpWsd" id="2pv81DOrpmc" role="1eOMHV">
                    <node concept="2IR5_U" id="2pv81DOrpmd" role="3uHU7B">
                      <ref role="2IR5_T" node="2pv81DOrplF" resolve="Growth factor" />
                    </node>
                    <node concept="3cmrfG" id="2pv81DOrpme" role="3uHU7w">
                      <property role="3cmrfH" value="1" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="37vLTw" id="2pv81DOrpmf" role="3uHU7w">
                <ref role="3cqZAo" node="2pv81DOrplO" resolve="i" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrpmg" role="2qAv_b" />
    </node>
    <node concept="2IOoT$" id="2pv81DOrpmh" role="13SN8L">
      <property role="TrG5h" value="Principal paid in" />
      <node concept="3cpWs3" id="2pv81DOrpmi" role="2IOoTz">
        <node concept="70n5B" id="2pv81DOrpmj" role="3uHU7B">
          <ref role="70ssT" node="2pv81DOrplj" resolve="Already saved" />
        </node>
        <node concept="17qRlL" id="2pv81DOrpmk" role="3uHU7w">
          <node concept="70n5B" id="2pv81DOrpml" role="3uHU7B">
            <ref role="70ssT" node="2pv81DOrplk" resolve="Monthly contribution" />
          </node>
          <node concept="2qAaX$" id="2pv81DOrpmm" role="3uHU7w">
            <ref role="2qAaXF" node="2pv81DOrplr" resolve="Months until retirement" />
          </node>
        </node>
      </node>
    </node>
    <node concept="2IOoT$" id="2pv81DOrpmn" role="13SN8L">
      <property role="TrG5h" value="Interest earned" />
      <node concept="3cpWsd" id="2pv81DOrpmo" role="2IOoTz">
        <node concept="2qAaX$" id="2pv81DOrpmp" role="3uHU7B">
          <ref role="2qAaXF" node="2pv81DOrplL" resolve="Fund at retirement" />
        </node>
        <node concept="2IR5_U" id="2pv81DOrpmq" role="3uHU7w">
          <ref role="2IR5_T" node="2pv81DOrpmh" resolve="Principal paid in" />
        </node>
      </node>
    </node>
    <node concept="2q_vqQ" id="2pv81DOrpmr" role="13SN8L">
      <property role="TrG5h" value="Months in retirement" />
      <node concept="3clFbS" id="2pv81DOrpms" role="2q_06$">
        <node concept="3cpWs6" id="2pv81DOrpmt" role="3cqZAp">
          <node concept="17qRlL" id="2pv81DOrpmu" role="3cqZAk">
            <node concept="70n5B" id="VVACfMYRHO" role="3uHU7B">
              <ref role="70ssT" node="2pv81DOrplh" resolve="Years in retirement" />
            </node>
            <node concept="3cmrfG" id="2pv81DOrpmy" role="3uHU7w">
              <property role="3cmrfH" value="12" />
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrpmz" role="2qAv_b" />
    </node>
    <node concept="2IOoT$" id="2pv81DOrpm$" role="13SN8L">
      <property role="TrG5h" value="Monthly return after retirement" />
      <node concept="FJ1c_" id="2pv81DOrpm_" role="2IOoTz">
        <node concept="70n5B" id="2pv81DOrpmA" role="3uHU7B">
          <ref role="70ssT" node="2pv81DOrplp" resolve="Return after retirement" />
        </node>
        <node concept="3cmrfG" id="2pv81DOrpmB" role="3uHU7w">
          <property role="3cmrfH" value="12" />
        </node>
      </node>
    </node>
    <node concept="2q_vqQ" id="VVACfMYILA" role="13SN8L">
      <property role="TrG5h" value="Monthly inflation factor" />
      <node concept="2qgqwh" id="VVACfMYILB" role="2qAv_b" />
      <node concept="3clFbS" id="VVACfMYILC" role="2q_06$">
        <node concept="3clFbJ" id="VVACfMYILD" role="3cqZAp">
          <node concept="2dkUwp" id="VVACfMYILE" role="3clFbw">
            <node concept="3cpWs3" id="VVACfMYILF" role="3uHU7B">
              <node concept="3cmrfG" id="VVACfMYILG" role="3uHU7B">
                <property role="3cmrfH" value="1" />
              </node>
              <node concept="70n5B" id="VVACfMYILH" role="3uHU7w">
                <ref role="70ssT" node="2pv81DOrplq" resolve="Inflation" />
              </node>
            </node>
            <node concept="3cmrfG" id="VVACfMYILI" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
          <node concept="3clFbS" id="VVACfMYILJ" role="3clFbx">
            <node concept="3cpWs6" id="VVACfMYILK" role="3cqZAp">
              <node concept="10M0yZ" id="VVACfMYILL" role="3cqZAk">
                <ref role="1PxDUh" to="wyt6:~Double" resolve="Double" />
                <ref role="3cqZAo" to="wyt6:~Double.NaN" resolve="NaN" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="VVACfMYILM" role="3cqZAp">
          <node concept="2YIFZM" id="VVACfMYILN" role="3cqZAk">
            <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
            <ref role="37wK5l" to="wyt6:~Math.pow(double,double)" resolve="pow" />
            <node concept="3cpWs3" id="VVACfMYILO" role="37wK5m">
              <node concept="3cmrfG" id="VVACfMYILP" role="3uHU7B">
                <property role="3cmrfH" value="1" />
              </node>
              <node concept="70n5B" id="VVACfMYILQ" role="3uHU7w">
                <ref role="70ssT" node="2pv81DOrplq" resolve="Inflation" />
              </node>
            </node>
            <node concept="FJ1c_" id="VVACfMYILR" role="37wK5m">
              <node concept="3b6qkQ" id="VVACfMYILS" role="3uHU7B">
                <property role="$nhwW" value="1.0" />
              </node>
              <node concept="3cmrfG" id="VVACfMYILT" role="3uHU7w">
                <property role="3cmrfH" value="12" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2q_vqQ" id="2pv81DOrpmC" role="13SN8L">
      <property role="TrG5h" value="Pension at retirement prices" />
      <node concept="3clFbS" id="2pv81DOrpmD" role="2q_06$">
        <node concept="3cpWs8" id="2pv81DOrpmE" role="3cqZAp">
          <node concept="3cpWsn" id="2pv81DOrpmF" role="3cpWs9">
            <property role="OYnhT" value="local variable" />
            <property role="TrG5h" value="months" />
            <node concept="2qAaX$" id="2pv81DOrpmG" role="33vP2m">
              <ref role="2qAaXF" node="2pv81DOrpmr" resolve="Months in retirement" />
            </node>
            <node concept="10P55v" id="2pv81DOrpmH" role="1tU5fm" />
          </node>
        </node>
        <node concept="3clFbJ" id="2pv81DOrpmI" role="3cqZAp">
          <node concept="2dkUwp" id="2pv81DOrpmJ" role="3clFbw">
            <node concept="37vLTw" id="2pv81DOrpmK" role="3uHU7B">
              <ref role="3cqZAo" node="2pv81DOrpmF" resolve="months" />
            </node>
            <node concept="3cmrfG" id="2pv81DOrpmL" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
          <node concept="3clFbS" id="2pv81DOrpmM" role="3clFbx">
            <node concept="3cpWs6" id="2pv81DOrpmN" role="3cqZAp">
              <node concept="10M0yZ" id="VVACfMYTNt" role="3cqZAk">
                <ref role="1PxDUh" to="wyt6:~Double" resolve="Double" />
                <ref role="3cqZAo" to="wyt6:~Double.NaN" resolve="NaN" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="2pv81DOrpmP" role="3cqZAp">
          <node concept="3cpWsn" id="2pv81DOrpmQ" role="3cpWs9">
            <property role="OYnhT" value="local variable" />
            <property role="TrG5h" value="realRate" />
            <node concept="3cpWsd" id="VVACfMYVT9" role="33vP2m">
              <node concept="FJ1c_" id="VVACfMYVTa" role="3uHU7B">
                <node concept="1eOMI4" id="VVACfMYVTb" role="3uHU7B">
                  <node concept="3cpWs3" id="VVACfMYVTc" role="1eOMHV">
                    <node concept="3cmrfG" id="VVACfMYVTd" role="3uHU7B">
                      <property role="3cmrfH" value="1" />
                    </node>
                    <node concept="2IR5_U" id="VVACfMYVTe" role="3uHU7w">
                      <ref role="2IR5_T" node="2pv81DOrpm$" resolve="Monthly return after retirement" />
                    </node>
                  </node>
                </node>
                <node concept="2qAaX$" id="VVACfMYVTf" role="3uHU7w">
                  <ref role="2qAaXF" node="VVACfMYILA" resolve="Monthly inflation factor" />
                </node>
              </node>
              <node concept="3cmrfG" id="VVACfMYVTg" role="3uHU7w">
                <property role="3cmrfH" value="1" />
              </node>
            </node>
            <node concept="10P55v" id="2pv81DOrpmS" role="1tU5fm" />
          </node>
        </node>
        <node concept="3clFbJ" id="2pv81DOrpmT" role="3cqZAp">
          <node concept="3eOVzh" id="2pv81DOrpmU" role="3clFbw">
            <node concept="2YIFZM" id="2pv81DOrpmV" role="3uHU7B">
              <ref role="37wK5l" to="wyt6:~Math.abs(double)" resolve="abs" />
              <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
              <node concept="37vLTw" id="2pv81DOrpmW" role="37wK5m">
                <ref role="3cqZAo" node="2pv81DOrpmQ" resolve="realRate" />
              </node>
            </node>
            <node concept="3b6qkQ" id="2pv81DOrpmX" role="3uHU7w">
              <property role="$nhwW" value="0.000000000001" />
            </node>
          </node>
          <node concept="3clFbS" id="2pv81DOrpmY" role="3clFbx">
            <node concept="3cpWs6" id="2pv81DOrpmZ" role="3cqZAp">
              <node concept="FJ1c_" id="2pv81DOrpn0" role="3cqZAk">
                <node concept="2qAaX$" id="2pv81DOrpn1" role="3uHU7B">
                  <ref role="2qAaXF" node="2pv81DOrplL" resolve="Fund at retirement" />
                </node>
                <node concept="37vLTw" id="2pv81DOrpn2" role="3uHU7w">
                  <ref role="3cqZAo" node="2pv81DOrpmF" resolve="months" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2pv81DOrpn3" role="3cqZAp">
          <node concept="FJ1c_" id="2pv81DOrpn4" role="3cqZAk">
            <node concept="17qRlL" id="2pv81DOrpn5" role="3uHU7B">
              <node concept="2qAaX$" id="2pv81DOrpn6" role="3uHU7B">
                <ref role="2qAaXF" node="2pv81DOrplL" resolve="Fund at retirement" />
              </node>
              <node concept="37vLTw" id="2pv81DOrpn7" role="3uHU7w">
                <ref role="3cqZAo" node="2pv81DOrpmQ" resolve="realRate" />
              </node>
            </node>
            <node concept="1eOMI4" id="2pv81DOrpn8" role="3uHU7w">
              <node concept="3cpWsd" id="2pv81DOrpn9" role="1eOMHV">
                <node concept="3cmrfG" id="2pv81DOrpna" role="3uHU7B">
                  <property role="3cmrfH" value="1" />
                </node>
                <node concept="2YIFZM" id="2pv81DOrpnb" role="3uHU7w">
                  <ref role="37wK5l" to="wyt6:~Math.pow(double,double)" resolve="pow" />
                  <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
                  <node concept="3cpWs3" id="2pv81DOrpnc" role="37wK5m">
                    <node concept="3cmrfG" id="2pv81DOrpnd" role="3uHU7B">
                      <property role="3cmrfH" value="1" />
                    </node>
                    <node concept="37vLTw" id="2pv81DOrpne" role="3uHU7w">
                      <ref role="3cqZAo" node="2pv81DOrpmQ" resolve="realRate" />
                    </node>
                  </node>
                  <node concept="1ZRNhn" id="2pv81DOrpnf" role="37wK5m">
                    <node concept="37vLTw" id="2pv81DOrpng" role="2$L3a6">
                      <ref role="3cqZAo" node="2pv81DOrpmF" resolve="months" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrpnh" role="2qAv_b" />
    </node>
    <node concept="2q_vqQ" id="2pv81DOrpni" role="13SN8L">
      <property role="TrG5h" value="Deflated pension" />
      <node concept="3clFbS" id="2pv81DOrpnj" role="2q_06$">
        <node concept="3cpWs8" id="2pv81DOrpnk" role="3cqZAp">
          <node concept="3cpWsn" id="2pv81DOrpnl" role="3cpWs9">
            <property role="OYnhT" value="local variable" />
            <property role="TrG5h" value="base" />
            <node concept="3cpWs3" id="2pv81DOrpnm" role="33vP2m">
              <node concept="3cmrfG" id="2pv81DOrpnn" role="3uHU7B">
                <property role="3cmrfH" value="1" />
              </node>
              <node concept="70n5B" id="2pv81DOrpno" role="3uHU7w">
                <ref role="70ssT" node="2pv81DOrplq" resolve="Inflation" />
              </node>
            </node>
            <node concept="10P55v" id="2pv81DOrpnp" role="1tU5fm" />
          </node>
        </node>
        <node concept="3cpWs6" id="2pv81DOrpnx" role="3cqZAp">
          <node concept="FJ1c_" id="2pv81DOrpny" role="3cqZAk">
            <node concept="2qAaX$" id="2pv81DOrpnz" role="3uHU7B">
              <ref role="2qAaXF" node="2pv81DOrpmC" resolve="Pension at retirement prices" />
            </node>
            <node concept="2YIFZM" id="2pv81DOrpn$" role="3uHU7w">
              <ref role="37wK5l" to="wyt6:~Math.pow(double,double)" resolve="pow" />
              <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
              <node concept="37vLTw" id="2pv81DOrpn_" role="37wK5m">
                <ref role="3cqZAo" node="2pv81DOrpnl" resolve="base" />
              </node>
              <node concept="FJ1c_" id="2pv81DOrpnA" role="37wK5m">
                <node concept="2qAaX$" id="2pv81DOrpnB" role="3uHU7B">
                  <ref role="2qAaXF" node="2pv81DOrplr" resolve="Months until retirement" />
                </node>
                <node concept="3cmrfG" id="2pv81DOrpnC" role="3uHU7w">
                  <property role="3cmrfH" value="12" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrpnD" role="2qAv_b" />
    </node>
    <node concept="2q_vqQ" id="2pv81DOrpnE" role="13SN8L">
      <property role="TrG5h" value="Replacement ratio" />
      <node concept="3clFbS" id="2pv81DOrpnF" role="2q_06$">
        <node concept="3clFbJ" id="2pv81DOrpnG" role="3cqZAp">
          <node concept="2dkUwp" id="2pv81DOrpnH" role="3clFbw">
            <node concept="70n5B" id="2pv81DOrpnI" role="3uHU7B">
              <ref role="70ssT" node="2pv81DOrpll" resolve="Current net salary" />
            </node>
            <node concept="3cmrfG" id="2pv81DOrpnJ" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
          <node concept="3clFbS" id="2pv81DOrpnK" role="3clFbx">
            <node concept="3cpWs6" id="2pv81DOrpnL" role="3cqZAp">
              <node concept="10M0yZ" id="VVACfMZ3zh" role="3cqZAk">
                <ref role="1PxDUh" to="wyt6:~Double" resolve="Double" />
                <ref role="3cqZAo" to="wyt6:~Double.NaN" resolve="NaN" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="2pv81DOrpnN" role="3cqZAp">
          <node concept="17qRlL" id="2pv81DOrpnO" role="3cqZAk">
            <node concept="FJ1c_" id="2pv81DOrpnP" role="3uHU7B">
              <node concept="2qAaX$" id="2pv81DOrpnQ" role="3uHU7B">
                <ref role="2qAaXF" node="2pv81DOrpni" resolve="Deflated pension" />
              </node>
              <node concept="70n5B" id="2pv81DOrpnR" role="3uHU7w">
                <ref role="70ssT" node="2pv81DOrpll" resolve="Current net salary" />
              </node>
            </node>
            <node concept="3cmrfG" id="2pv81DOrpnS" role="3uHU7w">
              <property role="3cmrfH" value="100" />
            </node>
          </node>
        </node>
      </node>
      <node concept="2qgqwh" id="2pv81DOrpnT" role="2qAv_b" />
    </node>
    <node concept="2IOoT$" id="2pv81DOrpnU" role="13SN8L">
      <property role="TrG5h" value="Shortfall amount" />
      <node concept="2YIFZM" id="2pv81DOrpnV" role="2IOoTz">
        <ref role="37wK5l" to="wyt6:~Math.max(double,double)" resolve="max" />
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <node concept="3cpWsd" id="2pv81DOrpnW" role="37wK5m">
          <node concept="70n5B" id="2pv81DOrpnX" role="3uHU7B">
            <ref role="70ssT" node="2pv81DOrplm" resolve="Desired monthly pension" />
          </node>
          <node concept="2qAaX$" id="2pv81DOrpnY" role="3uHU7w">
            <ref role="2qAaXF" node="2pv81DOrpni" resolve="Deflated pension" />
          </node>
        </node>
        <node concept="3cmrfG" id="2pv81DOrpnZ" role="37wK5m">
          <property role="3cmrfH" value="0" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpo0" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Projected fund" />
      <node concept="2YIFZM" id="VVACfMZ48P" role="70dZf">
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
        <node concept="3cpWs3" id="VVACfMZ48Q" role="37wK5m">
          <node concept="2qAaX$" id="VVACfMZ48R" role="3uHU7B">
            <ref role="2qAaXF" node="2pv81DOrplL" resolve="Fund at retirement" />
          </node>
          <node concept="3b6qkQ" id="VVACfMZ48S" role="3uHU7w">
            <property role="$nhwW" value="0.5" />
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpo3" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Interest component" />
      <node concept="2YIFZM" id="VVACfMZ6eH" role="70dZf">
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
        <node concept="3cpWs3" id="VVACfMZ6eI" role="37wK5m">
          <node concept="2IR5_U" id="VVACfMZ6eJ" role="3uHU7B">
            <ref role="2IR5_T" node="2pv81DOrpmn" resolve="Interest earned" />
          </node>
          <node concept="3b6qkQ" id="VVACfMZ6eK" role="3uHU7w">
            <property role="$nhwW" value="0.5" />
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpo6" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Monthly pension" />
      <node concept="2YIFZM" id="VVACfMZ6E2" role="70dZf">
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
        <node concept="3cpWs3" id="VVACfMZ6E3" role="37wK5m">
          <node concept="17qRlL" id="VVACfMZ6E4" role="3uHU7B">
            <node concept="2qAaX$" id="VVACfMZ6E5" role="3uHU7B">
              <ref role="2qAaXF" node="2pv81DOrpmC" resolve="Pension at retirement prices" />
            </node>
            <node concept="2qAaX$" id="VVACfMZ6E6" role="3uHU7w">
              <ref role="2qAaXF" node="VVACfMYILA" resolve="Monthly inflation factor" />
            </node>
          </node>
          <node concept="3b6qkQ" id="VVACfMZ6E7" role="3uHU7w">
            <property role="$nhwW" value="0.5" />
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpo9" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Real pension" />
      <node concept="2YIFZM" id="VVACfMZ8_N" role="70dZf">
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
        <node concept="3cpWs3" id="VVACfMZ8_O" role="37wK5m">
          <node concept="2qAaX$" id="VVACfMZ8_P" role="3uHU7B">
            <ref role="2qAaXF" node="2pv81DOrpni" resolve="Deflated pension" />
          </node>
          <node concept="3b6qkQ" id="VVACfMZ8_Q" role="3uHU7w">
            <property role="$nhwW" value="0.5" />
          </node>
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpoc" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIR/percent" />
      <property role="TrG5h" value="Replacement rate" />
      <node concept="FJ1c_" id="2pv81DOrpod" role="70dZf">
        <node concept="2YIFZM" id="VVACfMZ91f" role="3uHU7B">
          <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
          <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
          <node concept="3cpWs3" id="VVACfMZ91g" role="37wK5m">
            <node concept="17qRlL" id="VVACfMZ91h" role="3uHU7B">
              <node concept="2qAaX$" id="VVACfMZ91i" role="3uHU7B">
                <ref role="2qAaXF" node="2pv81DOrpnE" resolve="Replacement ratio" />
              </node>
              <node concept="3cmrfG" id="VVACfMZ91j" role="3uHU7w">
                <property role="3cmrfH" value="10" />
              </node>
            </node>
            <node concept="3b6qkQ" id="VVACfMZ91k" role="3uHU7w">
              <property role="$nhwW" value="0.5" />
            </node>
          </node>
        </node>
        <node concept="3b6qkQ" id="2pv81DOrpoi" role="3uHU7w">
          <property role="$nhwW" value="10.0" />
        </node>
      </node>
    </node>
    <node concept="6ZlIT" id="2pv81DOrpoj" role="13SN8L">
      <property role="13YcsM" value="1Oh785uUtIQ/amount" />
      <property role="TrG5h" value="Monthly shortfall" />
      <node concept="2YIFZM" id="VVACfMZd7D" role="70dZf">
        <ref role="1Pybhc" to="wyt6:~Math" resolve="Math" />
        <ref role="37wK5l" to="wyt6:~Math.floor(double)" resolve="floor" />
        <node concept="3cpWs3" id="VVACfMZd7E" role="37wK5m">
          <node concept="2IR5_U" id="VVACfMZd7F" role="3uHU7B">
            <ref role="2IR5_T" node="2pv81DOrpnU" resolve="Shortfall amount" />
          </node>
          <node concept="3b6qkQ" id="VVACfMZd7G" role="3uHU7w">
            <property role="$nhwW" value="0.5" />
          </node>
        </node>
      </node>
    </node>
    <node concept="1Pa9Pv" id="VVACfMZeKR" role="1p$NOl">
      <node concept="1PaTwC" id="VVACfMZeKS" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeKU" role="1PaTwD">
          <property role="3oM_SC" value="Estimate" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeKV" role="1PaTwD">
          <property role="3oM_SC" value="how" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeKW" role="1PaTwD">
          <property role="3oM_SC" value="much" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeKX" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeKY" role="1PaTwD">
          <property role="3oM_SC" value="income" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeKZ" role="1PaTwD">
          <property role="3oM_SC" value="your" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL0" role="1PaTwD">
          <property role="3oM_SC" value="savings" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL1" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL2" role="1PaTwD">
          <property role="3oM_SC" value="end-of-month" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL3" role="1PaTwD">
          <property role="3oM_SC" value="contributions" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL4" role="1PaTwD">
          <property role="3oM_SC" value="can" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL5" role="1PaTwD">
          <property role="3oM_SC" value="provide" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL6" role="1PaTwD">
          <property role="3oM_SC" value="in" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL7" role="1PaTwD">
          <property role="3oM_SC" value="retirement." />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeL8" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeLa" role="1PaTwD">
          <property role="3oM_SC" value="The" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLb" role="1PaTwD">
          <property role="3oM_SC" value="projected" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLc" role="1PaTwD">
          <property role="3oM_SC" value="fund" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLd" role="1PaTwD">
          <property role="3oM_SC" value="includes" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLe" role="1PaTwD">
          <property role="3oM_SC" value="interest." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLf" role="1PaTwD">
          <property role="3oM_SC" value="Investment" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLg" role="1PaTwD">
          <property role="3oM_SC" value="returns" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLh" role="1PaTwD">
          <property role="3oM_SC" value="are" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLi" role="1PaTwD">
          <property role="3oM_SC" value="nominal" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLj" role="1PaTwD">
          <property role="3oM_SC" value="annual" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLk" role="1PaTwD">
          <property role="3oM_SC" value="percentages" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLl" role="1PaTwD">
          <property role="3oM_SC" value="compounded" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLm" role="1PaTwD">
          <property role="3oM_SC" value="monthly." />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeLn" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeLp" role="1PaTwD">
          <property role="3oM_SC" value="Monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLq" role="1PaTwD">
          <property role="3oM_SC" value="pension" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLr" role="1PaTwD">
          <property role="3oM_SC" value="is" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLs" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLt" role="1PaTwD">
          <property role="3oM_SC" value="first" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLu" role="1PaTwD">
          <property role="3oM_SC" value="month-end" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLv" role="1PaTwD">
          <property role="3oM_SC" value="payment." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLw" role="1PaTwD">
          <property role="3oM_SC" value="Payments" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLx" role="1PaTwD">
          <property role="3oM_SC" value="then" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLy" role="1PaTwD">
          <property role="3oM_SC" value="track" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLz" role="1PaTwD">
          <property role="3oM_SC" value="inflation" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL$" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeL_" role="1PaTwD">
          <property role="3oM_SC" value="until" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLA" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLB" role="1PaTwD">
          <property role="3oM_SC" value="fund" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLC" role="1PaTwD">
          <property role="3oM_SC" value="runs" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLD" role="1PaTwD">
          <property role="3oM_SC" value="out" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLE" role="1PaTwD">
          <property role="3oM_SC" value="at" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLF" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLG" role="1PaTwD">
          <property role="3oM_SC" value="end" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLH" role="1PaTwD">
          <property role="3oM_SC" value="of" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLI" role="1PaTwD">
          <property role="3oM_SC" value="retirement." />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeLJ" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeLL" role="1PaTwD">
          <property role="3oM_SC" value="Real" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLM" role="1PaTwD">
          <property role="3oM_SC" value="pension" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLN" role="1PaTwD">
          <property role="3oM_SC" value="shows" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLO" role="1PaTwD">
          <property role="3oM_SC" value="what" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLP" role="1PaTwD">
          <property role="3oM_SC" value="each" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLQ" role="1PaTwD">
          <property role="3oM_SC" value="payment" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLR" role="1PaTwD">
          <property role="3oM_SC" value="buys" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLS" role="1PaTwD">
          <property role="3oM_SC" value="today." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLT" role="1PaTwD">
          <property role="3oM_SC" value="Enter" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLU" role="1PaTwD">
          <property role="3oM_SC" value="your" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLV" role="1PaTwD">
          <property role="3oM_SC" value="current" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLW" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLX" role="1PaTwD">
          <property role="3oM_SC" value="net" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLY" role="1PaTwD">
          <property role="3oM_SC" value="salary" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeLZ" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM0" role="1PaTwD">
          <property role="3oM_SC" value="desired" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM1" role="1PaTwD">
          <property role="3oM_SC" value="monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM2" role="1PaTwD">
          <property role="3oM_SC" value="pension" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM3" role="1PaTwD">
          <property role="3oM_SC" value="in" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM4" role="1PaTwD">
          <property role="3oM_SC" value="today's" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM5" role="1PaTwD">
          <property role="3oM_SC" value="money." />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeM6" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeM8" role="1PaTwD">
          <property role="3oM_SC" value="Replacement" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM9" role="1PaTwD">
          <property role="3oM_SC" value="rate" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMa" role="1PaTwD">
          <property role="3oM_SC" value="is" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMb" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMc" role="1PaTwD">
          <property role="3oM_SC" value="share" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMd" role="1PaTwD">
          <property role="3oM_SC" value="of" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMe" role="1PaTwD">
          <property role="3oM_SC" value="salary" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMf" role="1PaTwD">
          <property role="3oM_SC" value="covered" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMg" role="1PaTwD">
          <property role="3oM_SC" value="by" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMh" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMi" role="1PaTwD">
          <property role="3oM_SC" value="real" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMj" role="1PaTwD">
          <property role="3oM_SC" value="pension." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMk" role="1PaTwD">
          <property role="3oM_SC" value="Monthly" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMl" role="1PaTwD">
          <property role="3oM_SC" value="shortfall" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMm" role="1PaTwD">
          <property role="3oM_SC" value="is" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMn" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMo" role="1PaTwD">
          <property role="3oM_SC" value="gap" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMp" role="1PaTwD">
          <property role="3oM_SC" value="to" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMq" role="1PaTwD">
          <property role="3oM_SC" value="your" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMr" role="1PaTwD">
          <property role="3oM_SC" value="target," />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMs" role="1PaTwD">
          <property role="3oM_SC" value="if" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMt" role="1PaTwD">
          <property role="3oM_SC" value="any." />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeMu" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeMw" role="1PaTwD">
          <property role="3oM_SC" value="NaN" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMx" role="1PaTwD">
          <property role="3oM_SC" value="marks" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMy" role="1PaTwD">
          <property role="3oM_SC" value="an" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMz" role="1PaTwD">
          <property role="3oM_SC" value="undefined" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM$" role="1PaTwD">
          <property role="3oM_SC" value="result." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeM_" role="1PaTwD">
          <property role="3oM_SC" value="Retirement" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMA" role="1PaTwD">
          <property role="3oM_SC" value="age" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMB" role="1PaTwD">
          <property role="3oM_SC" value="must" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMC" role="1PaTwD">
          <property role="3oM_SC" value="be" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMD" role="1PaTwD">
          <property role="3oM_SC" value="at" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeME" role="1PaTwD">
          <property role="3oM_SC" value="least" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMF" role="1PaTwD">
          <property role="3oM_SC" value="your" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMG" role="1PaTwD">
          <property role="3oM_SC" value="current" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMH" role="1PaTwD">
          <property role="3oM_SC" value="age," />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMI" role="1PaTwD">
          <property role="3oM_SC" value="years" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMJ" role="1PaTwD">
          <property role="3oM_SC" value="in" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMK" role="1PaTwD">
          <property role="3oM_SC" value="retirement" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeML" role="1PaTwD">
          <property role="3oM_SC" value="must" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMM" role="1PaTwD">
          <property role="3oM_SC" value="be" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMN" role="1PaTwD">
          <property role="3oM_SC" value="positive," />
        </node>
      </node>
      <node concept="1PaTwC" id="VVACfMZeMO" role="1PaQFQ">
        <node concept="3oM_SD" id="VVACfMZeMQ" role="1PaTwD">
          <property role="3oM_SC" value="and" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMR" role="1PaTwD">
          <property role="3oM_SC" value="annual" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMS" role="1PaTwD">
          <property role="3oM_SC" value="inflation" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMT" role="1PaTwD">
          <property role="3oM_SC" value="must" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMU" role="1PaTwD">
          <property role="3oM_SC" value="exceed" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMV" role="1PaTwD">
          <property role="3oM_SC" value="-100%." />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMW" role="1PaTwD">
          <property role="3oM_SC" value="Only" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMX" role="1PaTwD">
          <property role="3oM_SC" value="the" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMY" role="1PaTwD">
          <property role="3oM_SC" value="replacement" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeMZ" role="1PaTwD">
          <property role="3oM_SC" value="rate" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeN0" role="1PaTwD">
          <property role="3oM_SC" value="requires" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeN1" role="1PaTwD">
          <property role="3oM_SC" value="a" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeN2" role="1PaTwD">
          <property role="3oM_SC" value="positive" />
        </node>
        <node concept="3oM_SD" id="VVACfMZeN3" role="1PaTwD">
          <property role="3oM_SC" value="salary." />
        </node>
      </node>
    </node>
  </node>
</model>

