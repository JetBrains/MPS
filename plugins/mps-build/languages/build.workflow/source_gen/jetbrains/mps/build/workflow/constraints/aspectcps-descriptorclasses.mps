<?xml version="1.0" encoding="UTF-8"?>
<model ref="00000000-0000-4000-5f02-5beb5f025beb/i:f21fb30(checkpoints/jetbrains.mps.build.workflow.constraints@descriptorclasses)">
  <persistence version="9" />
  <attribute name="checkpoint" value="DescriptorClasses" />
  <attribute name="generation-plan" value="AspectCPS" />
  <attribute name="user-objects" value="true" />
  <languages />
  <imports>
    <import index="fu7b" ref="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
    <import index="h228" ref="r:edc2e1a3-c4ab-4f36-a908-e29e4c77f1bb(jetbrains.mps.core.xml.constraints)" />
    <import index="o8zo" ref="r:314576fc-3aee-4386-a0a5-a38348ac317d(jetbrains.mps.scope)" />
    <import index="79pl" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel.runtime.base(MPS.Core/)" />
    <import index="zdap" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.util.text(MPS.IDEA/)" />
    <import index="mhfm" ref="3f233e7f-b8a6-46d2-a57f-795d56775243/java:org.jetbrains.annotations(Annotations/)" />
    <import index="mhbf" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.model(MPS.OpenAPI/)" />
    <import index="tpck" ref="r:00000000-0000-4000-0000-011c89590288(jetbrains.mps.lang.core.structure)" />
    <import index="c17a" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.language(MPS.OpenAPI/)" />
    <import index="i8bi" ref="r:c3548bac-30eb-4a2a-937c-0111d5697309(jetbrains.mps.lang.smodel.generator.smodelAdapter)" />
    <import index="2k9e" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel.adapter.structure(MPS.Core/)" />
    <import index="8xvf" ref="r:ed179f4d-7cf2-479d-8348-50c1fc63b96a(jetbrains.mps.build.workflow.structure)" />
    <import index="35tq" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.scope(MPS.Core/)" />
    <import index="ze1i" ref="8e98f4e2-decf-4e97-bf80-9109e8b759ee/java:jetbrains.mps.smodel.runtime(jetbrains.mps.lang.constraints.rules.runtime/)" />
    <import index="w1kc" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.smodel(MPS.Core/)" />
    <import index="79pm" ref="8e98f4e2-decf-4e97-bf80-9109e8b759ee/java:jetbrains.mps.smodel.runtime.base(jetbrains.mps.lang.constraints.rules.runtime/)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="iuxj" ref="r:64db3a92-5968-4a73-b456-34504a2d97a6(jetbrains.mps.core.xml.structure)" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1080223426719" name="jetbrains.mps.baseLanguage.structure.OrExpression" flags="nn" index="22lmx$" />
      <concept id="1153417849900" name="jetbrains.mps.baseLanguage.structure.GreaterThanOrEqualsExpression" flags="nn" index="2d3UOw" />
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="1465982738277781862" name="jetbrains.mps.baseLanguage.structure.PlaceholderMember" flags="nn" index="2tJIrI" />
      <concept id="1239714755177" name="jetbrains.mps.baseLanguage.structure.AbstractUnaryNumberOperation" flags="nn" index="2$Kvd9">
        <child id="1239714902950" name="expression" index="2$L3a6" />
      </concept>
      <concept id="1188207840427" name="jetbrains.mps.baseLanguage.structure.AnnotationInstance" flags="nn" index="2AHcQZ">
        <reference id="1188208074048" name="annotation" index="2AI5Lk" />
      </concept>
      <concept id="1188208481402" name="jetbrains.mps.baseLanguage.structure.HasAnnotation" flags="ngI" index="2AJDlI">
        <child id="1188208488637" name="annotation" index="2AJF6D" />
      </concept>
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1070475354124" name="jetbrains.mps.baseLanguage.structure.ThisExpression" flags="nn" index="Xjq3P" />
      <concept id="1070475587102" name="jetbrains.mps.baseLanguage.structure.SuperConstructorInvocation" flags="nn" index="XkiVB" />
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="1182160077978" name="jetbrains.mps.baseLanguage.structure.AnonymousClassCreator" flags="nn" index="YeOm9">
        <child id="1182160096073" name="cls" index="YeSDq" />
      </concept>
      <concept id="1081236700938" name="jetbrains.mps.baseLanguage.structure.StaticMethodDeclaration" flags="ig" index="2YIFZL" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1070534058343" name="jetbrains.mps.baseLanguage.structure.NullLiteral" flags="nn" index="10Nm6u" />
      <concept id="1070534644030" name="jetbrains.mps.baseLanguage.structure.BooleanType" flags="in" index="10P_77" />
      <concept id="1068390468198" name="jetbrains.mps.baseLanguage.structure.ClassConcept" flags="ig" index="312cEu">
        <property id="1221565133444" name="isFinal" index="1EXbeo" />
        <child id="1165602531693" name="superclass" index="1zkMxy" />
      </concept>
      <concept id="8353134822275456723" name="jetbrains.mps.baseLanguage.structure.HexLongLiteral" flags="ng" index="11gdke">
        <property id="8353134822275456796" name="hexValue" index="11gdj1" />
      </concept>
      <concept id="1068431474542" name="jetbrains.mps.baseLanguage.structure.VariableDeclaration" flags="ng" index="33uBYm">
        <property id="1176718929932" name="isFinal" index="3TUv4t" />
        <child id="1068431790190" name="initializer" index="33vP2m" />
      </concept>
      <concept id="1513279640923991009" name="jetbrains.mps.baseLanguage.structure.IGenericClassCreator" flags="ngI" index="366HgL">
        <property id="1513279640906337053" name="inferTypeParams" index="373rjd" />
      </concept>
      <concept id="1068498886296" name="jetbrains.mps.baseLanguage.structure.VariableReference" flags="nn" index="37vLTw">
        <reference id="1068581517664" name="variableDeclaration" index="3cqZAo" />
      </concept>
      <concept id="1068498886292" name="jetbrains.mps.baseLanguage.structure.ParameterDeclaration" flags="ir" index="37vLTG" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="1068580123132" name="jetbrains.mps.baseLanguage.structure.BaseMethodDeclaration" flags="ng" index="3clF44">
        <property id="4276006055363816570" name="isSynchronized" index="od$2w" />
        <property id="1181808852946" name="isFinal" index="DiZV1" />
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123165" name="jetbrains.mps.baseLanguage.structure.InstanceMethodDeclaration" flags="ig" index="3clFb_">
        <property id="1178608670077" name="isAbstract" index="1EzhhJ" />
      </concept>
      <concept id="1068580123152" name="jetbrains.mps.baseLanguage.structure.EqualsExpression" flags="nn" index="3clFbC" />
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123157" name="jetbrains.mps.baseLanguage.structure.Statement" flags="nn" index="3clFbH" />
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
      </concept>
      <concept id="1068580123136" name="jetbrains.mps.baseLanguage.structure.StatementList" flags="sn" stub="5293379017992965193" index="3clFbS">
        <child id="1068581517665" name="statement" index="3cqZAp" />
      </concept>
      <concept id="1068580123137" name="jetbrains.mps.baseLanguage.structure.BooleanConstant" flags="nn" index="3clFbT">
        <property id="1068580123138" name="value" index="3clFbU" />
      </concept>
      <concept id="1068580123140" name="jetbrains.mps.baseLanguage.structure.ConstructorDeclaration" flags="ig" index="3clFbW" />
      <concept id="1068580320020" name="jetbrains.mps.baseLanguage.structure.IntegerConstant" flags="nn" index="3cmrfG">
        <property id="1068580320021" name="value" index="3cmrfH" />
      </concept>
      <concept id="1068581242878" name="jetbrains.mps.baseLanguage.structure.ReturnStatement" flags="nn" index="3cpWs6">
        <child id="1068581517676" name="expression" index="3cqZAk" />
      </concept>
      <concept id="1068581242864" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement" flags="nn" index="3cpWs8">
        <child id="1068581242865" name="localVariableDeclaration" index="3cpWs9" />
      </concept>
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
      </concept>
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk" />
      <concept id="1107461130800" name="jetbrains.mps.baseLanguage.structure.Classifier" flags="ng" index="3pOWGL">
        <property id="521412098689998745" name="nonStatic" index="2bfB8j" />
        <child id="5375687026011219971" name="member" index="jymVt" unordered="true" />
      </concept>
      <concept id="7812454656619025412" name="jetbrains.mps.baseLanguage.structure.LocalMethodCall" flags="nn" index="1rXfSq" />
      <concept id="1107535904670" name="jetbrains.mps.baseLanguage.structure.ClassifierType" flags="in" index="3uibUv">
        <reference id="1107535924139" name="classifier" index="3uigEE" />
      </concept>
      <concept id="1081773326031" name="jetbrains.mps.baseLanguage.structure.BinaryOperation" flags="nn" index="3uHJSO">
        <child id="1081773367579" name="rightExpression" index="3uHU7w" />
        <child id="1081773367580" name="leftExpression" index="3uHU7B" />
      </concept>
      <concept id="1073239437375" name="jetbrains.mps.baseLanguage.structure.NotEqualsExpression" flags="nn" index="3y3z36" />
      <concept id="1178549954367" name="jetbrains.mps.baseLanguage.structure.IVisible" flags="ngI" index="1B3ioH">
        <child id="1178549979242" name="visibility" index="1B3o_S" />
      </concept>
      <concept id="6329021646629104954" name="jetbrains.mps.baseLanguage.structure.SingleLineComment" flags="nn" index="3SKdUt">
        <child id="8356039341262087992" name="line" index="1aUNEU" />
      </concept>
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1080120340718" name="jetbrains.mps.baseLanguage.structure.AndExpression" flags="nn" index="1Wc70l" />
      <concept id="1170345865475" name="jetbrains.mps.baseLanguage.structure.AnonymousClass" flags="ig" index="1Y3b0j">
        <reference id="1170346070688" name="classifier" index="1Y3XeK" />
        <child id="1201186121363" name="typeParameter" index="2Ghqu4" />
      </concept>
      <concept id="8064396509828172209" name="jetbrains.mps.baseLanguage.structure.UnaryMinus" flags="nn" index="1ZRNhn" />
    </language>
    <language id="b401a680-8325-4110-8fd3-84331ff25bef" name="jetbrains.mps.lang.generator">
      <concept id="5808518347809715508" name="jetbrains.mps.lang.generator.structure.GeneratorDebug_InputNode" flags="nn" index="385nmt">
        <property id="5808518347809748738" name="presentation" index="385vuF" />
        <child id="5808518347809747118" name="node" index="385v07" />
      </concept>
      <concept id="3864140621129707969" name="jetbrains.mps.lang.generator.structure.GeneratorDebug_Mappings" flags="nn" index="39dXUE">
        <child id="3864140621129713349" name="labels" index="39e2AI" />
      </concept>
      <concept id="3864140621129713351" name="jetbrains.mps.lang.generator.structure.GeneratorDebug_NodeMapEntry" flags="nn" index="39e2AG">
        <property id="5843998055530255671" name="isNewRoot" index="2mV_xN" />
        <reference id="3864140621129713371" name="inputOrigin" index="39e2AK" />
        <child id="5808518347809748862" name="inputNode" index="385vvn" />
        <child id="3864140621129713365" name="outputNode" index="39e2AY" />
      </concept>
      <concept id="3864140621129713348" name="jetbrains.mps.lang.generator.structure.GeneratorDebug_LabelEntry" flags="nn" index="39e2AJ">
        <property id="3864140621129715945" name="label" index="39e3Y2" />
        <child id="3864140621129715947" name="entries" index="39e3Y0" />
      </concept>
      <concept id="3864140621129713362" name="jetbrains.mps.lang.generator.structure.GeneratorDebug_NodeRef" flags="nn" index="39e2AT">
        <reference id="3864140621129713363" name="node" index="39e2AS" />
      </concept>
      <concept id="3637169702552512264" name="jetbrains.mps.lang.generator.structure.ElementaryNodeId" flags="ng" index="3u3nmq">
        <property id="3637169702552512269" name="nodeId" index="3u3nmv" />
      </concept>
    </language>
    <language id="df345b11-b8c7-4213-ac66-48d2a9b75d88" name="jetbrains.mps.baseLanguageInternal">
      <concept id="1238251434034" name="jetbrains.mps.baseLanguageInternal.structure.ExtractToConstantExpression" flags="ng" index="1dyn4i">
        <property id="1238251449050" name="fieldName" index="1dyqJU" />
        <child id="1238251454130" name="expression" index="1dyrYi" />
      </concept>
      <concept id="4927083583736784422" name="jetbrains.mps.baseLanguageInternal.structure.ExtractToSingleConstantExpression" flags="ng" index="1BaE9c">
        <property id="3566113306135792467" name="baseContainerName" index="1ouuDV" />
        <property id="4927083583736815155" name="uniqueFieldName" index="1BaxDp" />
        <child id="4927083583736819744" name="expression" index="1Bazha" />
      </concept>
      <concept id="1174294166120" name="jetbrains.mps.baseLanguageInternal.structure.InternalPartialInstanceMethodCall" flags="nn" index="1DoJHT">
        <property id="1174294288199" name="methodName" index="1Dpdpm" />
        <child id="1174313653259" name="returnType" index="1Ez5kq" />
        <child id="1174317636233" name="instance" index="1EMhIo" />
      </concept>
    </language>
    <language id="7866978e-a0f0-4cc7-81bc-4d213d9375e1" name="jetbrains.mps.lang.smodel">
      <concept id="1177026924588" name="jetbrains.mps.lang.smodel.structure.RefConcept_Reference" flags="nn" index="chp4Y">
        <reference id="1177026940964" name="conceptDeclaration" index="cht4Q" />
      </concept>
      <concept id="1171305280644" name="jetbrains.mps.lang.smodel.structure.Node_GetDescendantsOperation" flags="nn" index="2Rf3mk" />
      <concept id="1171310072040" name="jetbrains.mps.lang.smodel.structure.Node_GetContainingRootOperation" flags="nn" index="2Rxl7S" />
      <concept id="1180031783296" name="jetbrains.mps.lang.smodel.structure.Concept_IsSubConceptOfOperation" flags="nn" index="2Zo12i">
        <child id="1180031783297" name="conceptArgument" index="2Zo12j" />
      </concept>
      <concept id="2644386474300074836" name="jetbrains.mps.lang.smodel.structure.ConceptIdRefExpression" flags="nn" index="35c_gC">
        <reference id="2644386474300074837" name="conceptDeclaration" index="35c_gD" />
      </concept>
      <concept id="6677504323281689838" name="jetbrains.mps.lang.smodel.structure.SConceptType" flags="in" index="3bZ5Sz" />
      <concept id="1154546950173" name="jetbrains.mps.lang.smodel.structure.ConceptReference" flags="ng" index="3gn64h">
        <reference id="1154546997487" name="concept" index="3gnhBz" />
      </concept>
      <concept id="6039268229364358244" name="jetbrains.mps.lang.smodel.structure.ExactConceptCase" flags="ng" index="1pnPoh">
        <child id="6039268229364358388" name="body" index="1pnPq1" />
        <child id="6039268229364358387" name="concept" index="1pnPq6" />
      </concept>
      <concept id="5944356402132808749" name="jetbrains.mps.lang.smodel.structure.ConceptSwitchStatement" flags="nn" index="1_3QMa">
        <child id="6039268229365417680" name="defaultBlock" index="1prKM_" />
        <child id="5944356402132808753" name="case" index="1_3QMm" />
        <child id="5944356402132808752" name="expression" index="1_3QMn" />
      </concept>
      <concept id="1172326502327" name="jetbrains.mps.lang.smodel.structure.Concept_IsExactlyOperation" flags="nn" index="3O6GUB">
        <child id="1206733650006" name="conceptArgument" index="3QVz_e" />
      </concept>
      <concept id="1138055754698" name="jetbrains.mps.lang.smodel.structure.SNodeType" flags="in" index="3Tqbb2" />
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <property id="1193676396447" name="virtualPackage" index="3GE5qa" />
      </concept>
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text">
      <concept id="155656958578482948" name="jetbrains.mps.lang.text.structure.Word" flags="nn" index="3oM_SD">
        <property id="155656958578482949" name="value" index="3oM_SC" />
      </concept>
      <concept id="2535923850359271782" name="jetbrains.mps.lang.text.structure.Line" flags="nn" index="1PaTwC">
        <child id="2535923850359271783" name="elements" index="1PaTwD" />
      </concept>
    </language>
  </registry>
  <node concept="312cEu" id="0">
    <property role="3GE5qa" value="Structure" />
    <property role="TrG5h" value="BwfFileSet_Constraints" />
    <uo k="s:originTrace" v="n:7926701909975791098" />
    <node concept="3Tm1VV" id="1" role="1B3o_S">
      <uo k="s:originTrace" v="n:7926701909975791098" />
    </node>
    <node concept="3uibUv" id="2" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:7926701909975791098" />
    </node>
    <node concept="3clFbW" id="3" role="jymVt">
      <uo k="s:originTrace" v="n:7926701909975791098" />
      <node concept="37vLTG" id="6" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="3uibUv" id="9" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
        </node>
      </node>
      <node concept="3cqZAl" id="7" role="3clF45">
        <uo k="s:originTrace" v="n:7926701909975791098" />
      </node>
      <node concept="3clFbS" id="8" role="3clF47">
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="XkiVB" id="a" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
          <node concept="1BaE9c" id="c" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfFileSet$8N" />
            <uo k="s:originTrace" v="n:7926701909975791098" />
            <node concept="2YIFZM" id="e" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:7926701909975791098" />
              <node concept="11gdke" id="f" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:7926701909975791098" />
              </node>
              <node concept="11gdke" id="g" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:7926701909975791098" />
              </node>
              <node concept="11gdke" id="h" role="37wK5m">
                <property role="11gdj1" value="6e014d63c07ebd1bL" />
                <uo k="s:originTrace" v="n:7926701909975791098" />
              </node>
              <node concept="Xl_RD" id="i" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfFileSet" />
                <uo k="s:originTrace" v="n:7926701909975791098" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="d" role="37wK5m">
            <ref role="3cqZAo" node="6" resolve="initContext" />
            <uo k="s:originTrace" v="n:7926701909975791098" />
          </node>
        </node>
        <node concept="3clFbF" id="b" role="3cqZAp">
          <uo k="s:originTrace" v="n:7926701909975791098" />
          <node concept="1rXfSq" id="j" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.setCanBeParent(jetbrains.mps.smodel.runtime.ConstraintFunction)" resolve="setCanBeParent" />
            <uo k="s:originTrace" v="n:7926701909975791098" />
            <node concept="2ShNRf" id="k" role="37wK5m">
              <uo k="s:originTrace" v="n:7926701909975791098" />
              <node concept="YeOm9" id="l" role="2ShVmc">
                <uo k="s:originTrace" v="n:7926701909975791098" />
                <node concept="1Y3b0j" id="m" role="YeSDq">
                  <property role="2bfB8j" value="true" />
                  <ref role="1Y3XeK" to="ze1i:~ConstraintFunction" resolve="ConstraintFunction" />
                  <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                  <uo k="s:originTrace" v="n:7926701909975791098" />
                  <node concept="3Tm1VV" id="n" role="1B3o_S">
                    <uo k="s:originTrace" v="n:7926701909975791098" />
                  </node>
                  <node concept="3clFb_" id="o" role="jymVt">
                    <property role="1EzhhJ" value="false" />
                    <property role="TrG5h" value="invoke" />
                    <property role="DiZV1" value="false" />
                    <property role="od$2w" value="false" />
                    <uo k="s:originTrace" v="n:7926701909975791098" />
                    <node concept="3Tm1VV" id="r" role="1B3o_S">
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                    </node>
                    <node concept="2AHcQZ" id="s" role="2AJF6D">
                      <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                    </node>
                    <node concept="3uibUv" id="t" role="3clF45">
                      <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                    </node>
                    <node concept="37vLTG" id="u" role="3clF46">
                      <property role="TrG5h" value="context" />
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                      <node concept="3uibUv" id="x" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                      <node concept="2AHcQZ" id="y" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                    </node>
                    <node concept="37vLTG" id="v" role="3clF46">
                      <property role="TrG5h" value="checkingNodeContext" />
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                      <node concept="3uibUv" id="z" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                      <node concept="2AHcQZ" id="$" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="w" role="3clF47">
                      <uo k="s:originTrace" v="n:7926701909975791098" />
                      <node concept="3cpWs8" id="_" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                        <node concept="3cpWsn" id="E" role="3cpWs9">
                          <property role="TrG5h" value="result" />
                          <uo k="s:originTrace" v="n:7926701909975791098" />
                          <node concept="10P_77" id="F" role="1tU5fm">
                            <uo k="s:originTrace" v="n:7926701909975791098" />
                          </node>
                          <node concept="1rXfSq" id="G" role="33vP2m">
                            <ref role="37wK5l" node="5" resolve="staticCanBeAParent" />
                            <uo k="s:originTrace" v="n:7926701909975791098" />
                            <node concept="2OqwBi" id="H" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                              <node concept="37vLTw" id="L" role="2Oq$k0">
                                <ref role="3cqZAo" node="u" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                              <node concept="liA8E" id="M" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getNode()" resolve="getNode" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="I" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                              <node concept="37vLTw" id="N" role="2Oq$k0">
                                <ref role="3cqZAo" node="u" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                              <node concept="liA8E" id="O" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildNode()" resolve="getChildNode" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="J" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                              <node concept="37vLTw" id="P" role="2Oq$k0">
                                <ref role="3cqZAo" node="u" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                              <node concept="liA8E" id="Q" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildConcept()" resolve="getChildConcept" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="K" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                              <node concept="37vLTw" id="R" role="2Oq$k0">
                                <ref role="3cqZAo" node="u" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                              <node concept="liA8E" id="S" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getLink()" resolve="getLink" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="A" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                      <node concept="3clFbJ" id="B" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                        <node concept="3clFbS" id="T" role="3clFbx">
                          <uo k="s:originTrace" v="n:7926701909975791098" />
                          <node concept="3clFbF" id="V" role="3cqZAp">
                            <uo k="s:originTrace" v="n:7926701909975791098" />
                            <node concept="2OqwBi" id="W" role="3clFbG">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                              <node concept="37vLTw" id="X" role="2Oq$k0">
                                <ref role="3cqZAo" node="v" resolve="checkingNodeContext" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                              </node>
                              <node concept="liA8E" id="Y" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                                <uo k="s:originTrace" v="n:7926701909975791098" />
                                <node concept="1dyn4i" id="Z" role="37wK5m">
                                  <property role="1dyqJU" value="canBeParentBreakingPoint" />
                                  <uo k="s:originTrace" v="n:7926701909975791098" />
                                  <node concept="2ShNRf" id="10" role="1dyrYi">
                                    <uo k="s:originTrace" v="n:7926701909975791098" />
                                    <node concept="1pGfFk" id="11" role="2ShVmc">
                                      <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                                      <uo k="s:originTrace" v="n:7926701909975791098" />
                                      <node concept="Xl_RD" id="12" role="37wK5m">
                                        <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                                        <uo k="s:originTrace" v="n:7926701909975791098" />
                                      </node>
                                      <node concept="Xl_RD" id="13" role="37wK5m">
                                        <property role="Xl_RC" value="1227128029536580189" />
                                        <uo k="s:originTrace" v="n:7926701909975791098" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="1Wc70l" id="U" role="3clFbw">
                          <uo k="s:originTrace" v="n:7926701909975791098" />
                          <node concept="3y3z36" id="14" role="3uHU7w">
                            <uo k="s:originTrace" v="n:7926701909975791098" />
                            <node concept="10Nm6u" id="16" role="3uHU7w">
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                            </node>
                            <node concept="37vLTw" id="17" role="3uHU7B">
                              <ref role="3cqZAo" node="v" resolve="checkingNodeContext" />
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                            </node>
                          </node>
                          <node concept="3fqX7Q" id="15" role="3uHU7B">
                            <uo k="s:originTrace" v="n:7926701909975791098" />
                            <node concept="37vLTw" id="18" role="3fr31v">
                              <ref role="3cqZAo" node="E" resolve="result" />
                              <uo k="s:originTrace" v="n:7926701909975791098" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="C" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                      </node>
                      <node concept="3clFbF" id="D" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975791098" />
                        <node concept="37vLTw" id="19" role="3clFbG">
                          <ref role="3cqZAo" node="E" resolve="result" />
                          <uo k="s:originTrace" v="n:7926701909975791098" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3uibUv" id="p" role="2Ghqu4">
                    <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                    <uo k="s:originTrace" v="n:7926701909975791098" />
                  </node>
                  <node concept="3uibUv" id="q" role="2Ghqu4">
                    <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                    <uo k="s:originTrace" v="n:7926701909975791098" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="4" role="jymVt">
      <uo k="s:originTrace" v="n:7926701909975791098" />
    </node>
    <node concept="2YIFZL" id="5" role="jymVt">
      <property role="TrG5h" value="staticCanBeAParent" />
      <uo k="s:originTrace" v="n:7926701909975791098" />
      <node concept="10P_77" id="1a" role="3clF45">
        <uo k="s:originTrace" v="n:7926701909975791098" />
      </node>
      <node concept="3Tm6S6" id="1b" role="1B3o_S">
        <uo k="s:originTrace" v="n:7926701909975791098" />
      </node>
      <node concept="3clFbS" id="1c" role="3clF47">
        <uo k="s:originTrace" v="n:1227128029536580190" />
        <node concept="3clFbF" id="1h" role="3cqZAp">
          <uo k="s:originTrace" v="n:1227128029536580191" />
          <node concept="22lmx$" id="1i" role="3clFbG">
            <uo k="s:originTrace" v="n:1227128029536580192" />
            <node concept="2OqwBi" id="1j" role="3uHU7w">
              <uo k="s:originTrace" v="n:1227128029536580193" />
              <node concept="37vLTw" id="1l" role="2Oq$k0">
                <ref role="3cqZAo" node="1f" resolve="childConcept" />
                <uo k="s:originTrace" v="n:1227128029536580201" />
              </node>
              <node concept="3O6GUB" id="1m" role="2OqNvi">
                <uo k="s:originTrace" v="n:1227128029536580195" />
                <node concept="chp4Y" id="1n" role="3QVz_e">
                  <ref role="cht4Q" to="8xvf:5KZfyKsVOKv" resolve="BwfPathReference" />
                  <uo k="s:originTrace" v="n:1227128029536580196" />
                </node>
              </node>
            </node>
            <node concept="2OqwBi" id="1k" role="3uHU7B">
              <uo k="s:originTrace" v="n:1227128029536580197" />
              <node concept="37vLTw" id="1o" role="2Oq$k0">
                <ref role="3cqZAo" node="1f" resolve="childConcept" />
                <uo k="s:originTrace" v="n:1227128029536580202" />
              </node>
              <node concept="3O6GUB" id="1p" role="2OqNvi">
                <uo k="s:originTrace" v="n:1227128029536580199" />
                <node concept="chp4Y" id="1q" role="3QVz_e">
                  <ref role="cht4Q" to="iuxj:5M4a$b5iL2M" resolve="XmlElement" />
                  <uo k="s:originTrace" v="n:1227128029536580200" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="1d" role="3clF46">
        <property role="TrG5h" value="node" />
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="3uibUv" id="1r" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
        </node>
      </node>
      <node concept="37vLTG" id="1e" role="3clF46">
        <property role="TrG5h" value="childNode" />
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="3uibUv" id="1s" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
        </node>
      </node>
      <node concept="37vLTG" id="1f" role="3clF46">
        <property role="TrG5h" value="childConcept" />
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="3uibUv" id="1t" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SAbstractConcept" resolve="SAbstractConcept" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
        </node>
      </node>
      <node concept="37vLTG" id="1g" role="3clF46">
        <property role="TrG5h" value="link" />
        <uo k="s:originTrace" v="n:7926701909975791098" />
        <node concept="3uibUv" id="1u" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SContainmentLink" resolve="SContainmentLink" />
          <uo k="s:originTrace" v="n:7926701909975791098" />
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="1v">
    <property role="3GE5qa" value="Structure" />
    <property role="TrG5h" value="BwfJavaClassPath_Constraints" />
    <uo k="s:originTrace" v="n:7926701909975915317" />
    <node concept="3Tm1VV" id="1w" role="1B3o_S">
      <uo k="s:originTrace" v="n:7926701909975915317" />
    </node>
    <node concept="3uibUv" id="1x" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:7926701909975915317" />
    </node>
    <node concept="3clFbW" id="1y" role="jymVt">
      <uo k="s:originTrace" v="n:7926701909975915317" />
      <node concept="37vLTG" id="1_" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="3uibUv" id="1C" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
        </node>
      </node>
      <node concept="3cqZAl" id="1A" role="3clF45">
        <uo k="s:originTrace" v="n:7926701909975915317" />
      </node>
      <node concept="3clFbS" id="1B" role="3clF47">
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="XkiVB" id="1D" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
          <node concept="1BaE9c" id="1F" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfJavaClassPath$at" />
            <uo k="s:originTrace" v="n:7926701909975915317" />
            <node concept="2YIFZM" id="1H" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:7926701909975915317" />
              <node concept="11gdke" id="1I" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:7926701909975915317" />
              </node>
              <node concept="11gdke" id="1J" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:7926701909975915317" />
              </node>
              <node concept="11gdke" id="1K" role="37wK5m">
                <property role="11gdj1" value="5c3f3e2c1cede077L" />
                <uo k="s:originTrace" v="n:7926701909975915317" />
              </node>
              <node concept="Xl_RD" id="1L" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfJavaClassPath" />
                <uo k="s:originTrace" v="n:7926701909975915317" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="1G" role="37wK5m">
            <ref role="3cqZAo" node="1_" resolve="initContext" />
            <uo k="s:originTrace" v="n:7926701909975915317" />
          </node>
        </node>
        <node concept="3clFbF" id="1E" role="3cqZAp">
          <uo k="s:originTrace" v="n:7926701909975915317" />
          <node concept="1rXfSq" id="1M" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.setCanBeParent(jetbrains.mps.smodel.runtime.ConstraintFunction)" resolve="setCanBeParent" />
            <uo k="s:originTrace" v="n:7926701909975915317" />
            <node concept="2ShNRf" id="1N" role="37wK5m">
              <uo k="s:originTrace" v="n:7926701909975915317" />
              <node concept="YeOm9" id="1O" role="2ShVmc">
                <uo k="s:originTrace" v="n:7926701909975915317" />
                <node concept="1Y3b0j" id="1P" role="YeSDq">
                  <property role="2bfB8j" value="true" />
                  <ref role="1Y3XeK" to="ze1i:~ConstraintFunction" resolve="ConstraintFunction" />
                  <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                  <uo k="s:originTrace" v="n:7926701909975915317" />
                  <node concept="3Tm1VV" id="1Q" role="1B3o_S">
                    <uo k="s:originTrace" v="n:7926701909975915317" />
                  </node>
                  <node concept="3clFb_" id="1R" role="jymVt">
                    <property role="1EzhhJ" value="false" />
                    <property role="TrG5h" value="invoke" />
                    <property role="DiZV1" value="false" />
                    <property role="od$2w" value="false" />
                    <uo k="s:originTrace" v="n:7926701909975915317" />
                    <node concept="3Tm1VV" id="1U" role="1B3o_S">
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                    </node>
                    <node concept="2AHcQZ" id="1V" role="2AJF6D">
                      <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                    </node>
                    <node concept="3uibUv" id="1W" role="3clF45">
                      <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                    </node>
                    <node concept="37vLTG" id="1X" role="3clF46">
                      <property role="TrG5h" value="context" />
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                      <node concept="3uibUv" id="20" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                      <node concept="2AHcQZ" id="21" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                    </node>
                    <node concept="37vLTG" id="1Y" role="3clF46">
                      <property role="TrG5h" value="checkingNodeContext" />
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                      <node concept="3uibUv" id="22" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                      <node concept="2AHcQZ" id="23" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="1Z" role="3clF47">
                      <uo k="s:originTrace" v="n:7926701909975915317" />
                      <node concept="3cpWs8" id="24" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                        <node concept="3cpWsn" id="29" role="3cpWs9">
                          <property role="TrG5h" value="result" />
                          <uo k="s:originTrace" v="n:7926701909975915317" />
                          <node concept="10P_77" id="2a" role="1tU5fm">
                            <uo k="s:originTrace" v="n:7926701909975915317" />
                          </node>
                          <node concept="1rXfSq" id="2b" role="33vP2m">
                            <ref role="37wK5l" node="1$" resolve="staticCanBeAParent" />
                            <uo k="s:originTrace" v="n:7926701909975915317" />
                            <node concept="2OqwBi" id="2c" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                              <node concept="37vLTw" id="2g" role="2Oq$k0">
                                <ref role="3cqZAo" node="1X" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                              <node concept="liA8E" id="2h" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getNode()" resolve="getNode" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="2d" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                              <node concept="37vLTw" id="2i" role="2Oq$k0">
                                <ref role="3cqZAo" node="1X" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                              <node concept="liA8E" id="2j" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildNode()" resolve="getChildNode" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="2e" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                              <node concept="37vLTw" id="2k" role="2Oq$k0">
                                <ref role="3cqZAo" node="1X" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                              <node concept="liA8E" id="2l" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildConcept()" resolve="getChildConcept" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="2f" role="37wK5m">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                              <node concept="37vLTw" id="2m" role="2Oq$k0">
                                <ref role="3cqZAo" node="1X" resolve="context" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                              <node concept="liA8E" id="2n" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getLink()" resolve="getLink" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="25" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                      <node concept="3clFbJ" id="26" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                        <node concept="3clFbS" id="2o" role="3clFbx">
                          <uo k="s:originTrace" v="n:7926701909975915317" />
                          <node concept="3clFbF" id="2q" role="3cqZAp">
                            <uo k="s:originTrace" v="n:7926701909975915317" />
                            <node concept="2OqwBi" id="2r" role="3clFbG">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                              <node concept="37vLTw" id="2s" role="2Oq$k0">
                                <ref role="3cqZAo" node="1Y" resolve="checkingNodeContext" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                              </node>
                              <node concept="liA8E" id="2t" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                                <uo k="s:originTrace" v="n:7926701909975915317" />
                                <node concept="1dyn4i" id="2u" role="37wK5m">
                                  <property role="1dyqJU" value="canBeParentBreakingPoint" />
                                  <uo k="s:originTrace" v="n:7926701909975915317" />
                                  <node concept="2ShNRf" id="2v" role="1dyrYi">
                                    <uo k="s:originTrace" v="n:7926701909975915317" />
                                    <node concept="1pGfFk" id="2w" role="2ShVmc">
                                      <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                                      <uo k="s:originTrace" v="n:7926701909975915317" />
                                      <node concept="Xl_RD" id="2x" role="37wK5m">
                                        <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                                        <uo k="s:originTrace" v="n:7926701909975915317" />
                                      </node>
                                      <node concept="Xl_RD" id="2y" role="37wK5m">
                                        <property role="Xl_RC" value="1227128029536580229" />
                                        <uo k="s:originTrace" v="n:7926701909975915317" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="1Wc70l" id="2p" role="3clFbw">
                          <uo k="s:originTrace" v="n:7926701909975915317" />
                          <node concept="3y3z36" id="2z" role="3uHU7w">
                            <uo k="s:originTrace" v="n:7926701909975915317" />
                            <node concept="10Nm6u" id="2_" role="3uHU7w">
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                            </node>
                            <node concept="37vLTw" id="2A" role="3uHU7B">
                              <ref role="3cqZAo" node="1Y" resolve="checkingNodeContext" />
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                            </node>
                          </node>
                          <node concept="3fqX7Q" id="2$" role="3uHU7B">
                            <uo k="s:originTrace" v="n:7926701909975915317" />
                            <node concept="37vLTw" id="2B" role="3fr31v">
                              <ref role="3cqZAo" node="29" resolve="result" />
                              <uo k="s:originTrace" v="n:7926701909975915317" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="27" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                      </node>
                      <node concept="3clFbF" id="28" role="3cqZAp">
                        <uo k="s:originTrace" v="n:7926701909975915317" />
                        <node concept="37vLTw" id="2C" role="3clFbG">
                          <ref role="3cqZAo" node="29" resolve="result" />
                          <uo k="s:originTrace" v="n:7926701909975915317" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3uibUv" id="1S" role="2Ghqu4">
                    <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                    <uo k="s:originTrace" v="n:7926701909975915317" />
                  </node>
                  <node concept="3uibUv" id="1T" role="2Ghqu4">
                    <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                    <uo k="s:originTrace" v="n:7926701909975915317" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="1z" role="jymVt">
      <uo k="s:originTrace" v="n:7926701909975915317" />
    </node>
    <node concept="2YIFZL" id="1$" role="jymVt">
      <property role="TrG5h" value="staticCanBeAParent" />
      <uo k="s:originTrace" v="n:7926701909975915317" />
      <node concept="10P_77" id="2D" role="3clF45">
        <uo k="s:originTrace" v="n:7926701909975915317" />
      </node>
      <node concept="3Tm6S6" id="2E" role="1B3o_S">
        <uo k="s:originTrace" v="n:7926701909975915317" />
      </node>
      <node concept="3clFbS" id="2F" role="3clF47">
        <uo k="s:originTrace" v="n:1227128029536580230" />
        <node concept="3clFbF" id="2K" role="3cqZAp">
          <uo k="s:originTrace" v="n:1227128029536580231" />
          <node concept="22lmx$" id="2L" role="3clFbG">
            <uo k="s:originTrace" v="n:1227128029536580232" />
            <node concept="2OqwBi" id="2M" role="3uHU7w">
              <uo k="s:originTrace" v="n:1227128029536580233" />
              <node concept="37vLTw" id="2O" role="2Oq$k0">
                <ref role="3cqZAo" node="2I" resolve="childConcept" />
                <uo k="s:originTrace" v="n:1227128029536580246" />
              </node>
              <node concept="2Zo12i" id="2P" role="2OqNvi">
                <uo k="s:originTrace" v="n:1227128029536580235" />
                <node concept="chp4Y" id="2Q" role="2Zo12j">
                  <ref role="cht4Q" to="tpck:2ULFgo8_XDk" resolve="NodeAttribute" />
                  <uo k="s:originTrace" v="n:1227128029536580236" />
                </node>
              </node>
            </node>
            <node concept="22lmx$" id="2N" role="3uHU7B">
              <uo k="s:originTrace" v="n:1227128029536580237" />
              <node concept="2OqwBi" id="2R" role="3uHU7B">
                <uo k="s:originTrace" v="n:1227128029536580238" />
                <node concept="37vLTw" id="2T" role="2Oq$k0">
                  <ref role="3cqZAo" node="2I" resolve="childConcept" />
                  <uo k="s:originTrace" v="n:1227128029536580247" />
                </node>
                <node concept="3O6GUB" id="2U" role="2OqNvi">
                  <uo k="s:originTrace" v="n:1227128029536580240" />
                  <node concept="chp4Y" id="2V" role="3QVz_e">
                    <ref role="cht4Q" to="iuxj:5M4a$b5iL2M" resolve="XmlElement" />
                    <uo k="s:originTrace" v="n:1227128029536580241" />
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="2S" role="3uHU7w">
                <uo k="s:originTrace" v="n:1227128029536580242" />
                <node concept="37vLTw" id="2W" role="2Oq$k0">
                  <ref role="3cqZAo" node="2I" resolve="childConcept" />
                  <uo k="s:originTrace" v="n:1227128029536580248" />
                </node>
                <node concept="3O6GUB" id="2X" role="2OqNvi">
                  <uo k="s:originTrace" v="n:1227128029536580244" />
                  <node concept="chp4Y" id="2Y" role="3QVz_e">
                    <ref role="cht4Q" to="8xvf:5KZfyKsVOKv" resolve="BwfPathReference" />
                    <uo k="s:originTrace" v="n:1227128029536580245" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="2G" role="3clF46">
        <property role="TrG5h" value="node" />
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="3uibUv" id="2Z" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
        </node>
      </node>
      <node concept="37vLTG" id="2H" role="3clF46">
        <property role="TrG5h" value="childNode" />
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="3uibUv" id="30" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
        </node>
      </node>
      <node concept="37vLTG" id="2I" role="3clF46">
        <property role="TrG5h" value="childConcept" />
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="3uibUv" id="31" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SAbstractConcept" resolve="SAbstractConcept" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
        </node>
      </node>
      <node concept="37vLTG" id="2J" role="3clF46">
        <property role="TrG5h" value="link" />
        <uo k="s:originTrace" v="n:7926701909975915317" />
        <node concept="3uibUv" id="32" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SContainmentLink" resolve="SContainmentLink" />
          <uo k="s:originTrace" v="n:7926701909975915317" />
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="33">
    <property role="TrG5h" value="BwfParallel_Constraints" />
    <uo k="s:originTrace" v="n:2597035710106934751" />
    <node concept="3Tm1VV" id="34" role="1B3o_S">
      <uo k="s:originTrace" v="n:2597035710106934751" />
    </node>
    <node concept="3uibUv" id="35" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:2597035710106934751" />
    </node>
    <node concept="3clFbW" id="36" role="jymVt">
      <uo k="s:originTrace" v="n:2597035710106934751" />
      <node concept="37vLTG" id="39" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:2597035710106934751" />
        <node concept="3uibUv" id="3c" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
      </node>
      <node concept="3cqZAl" id="3a" role="3clF45">
        <uo k="s:originTrace" v="n:2597035710106934751" />
      </node>
      <node concept="3clFbS" id="3b" role="3clF47">
        <uo k="s:originTrace" v="n:2597035710106934751" />
        <node concept="XkiVB" id="3d" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="1BaE9c" id="3f" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfParallel$OE" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="2YIFZM" id="3h" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="11gdke" id="3i" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
              </node>
              <node concept="11gdke" id="3j" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
              </node>
              <node concept="11gdke" id="3k" role="37wK5m">
                <property role="11gdj1" value="2dbf60a9d696d2b0L" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
              </node>
              <node concept="Xl_RD" id="3l" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfParallel" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="3g" role="37wK5m">
            <ref role="3cqZAo" node="39" resolve="initContext" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="3clFbF" id="3e" role="3cqZAp">
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="1rXfSq" id="3m" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.record(jetbrains.mps.smodel.runtime.PropertyConstraintsDescriptor)" resolve="record" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="2ShNRf" id="3n" role="37wK5m">
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="1pGfFk" id="3o" role="2ShVmc">
                <ref role="37wK5l" node="3q" resolve="BwfParallel_Constraints.ThreadCount_PD" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="Xjq3P" id="3p" role="37wK5m">
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="37" role="jymVt">
      <uo k="s:originTrace" v="n:2597035710106934751" />
    </node>
    <node concept="312cEu" id="38" role="jymVt">
      <property role="1EXbeo" value="true" />
      <property role="TrG5h" value="ThreadCount_PD" />
      <uo k="s:originTrace" v="n:2597035710106934751" />
      <node concept="3clFbW" id="3q" role="jymVt">
        <uo k="s:originTrace" v="n:2597035710106934751" />
        <node concept="3cqZAl" id="3u" role="3clF45">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="3Tm1VV" id="3v" role="1B3o_S">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="3clFbS" id="3w" role="3clF47">
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="XkiVB" id="3y" role="3cqZAp">
            <ref role="37wK5l" to="79pm:~BasePropertyConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SProperty,jetbrains.mps.smodel.runtime.ConstraintsDescriptor,boolean,boolean,boolean)" resolve="BasePropertyConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="1BaE9c" id="3z" role="37wK5m">
              <property role="1ouuDV" value="PROPS" />
              <property role="1BaxDp" value="threadCount$80pJ" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="2YIFZM" id="3C" role="1Bazha">
                <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getProperty(long,long,long,long,java.lang.String)" resolve="getProperty" />
                <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="11gdke" id="3D" role="37wK5m">
                  <property role="11gdj1" value="698a8d22a10447a0L" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="11gdke" id="3E" role="37wK5m">
                  <property role="11gdj1" value="ba8d10e3ec237f13L" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="11gdke" id="3F" role="37wK5m">
                  <property role="11gdj1" value="2dbf60a9d696d2b0L" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="11gdke" id="3G" role="37wK5m">
                  <property role="11gdj1" value="240a8637f9d9549cL" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="Xl_RD" id="3H" role="37wK5m">
                  <property role="Xl_RC" value="threadCount" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="3$" role="37wK5m">
              <ref role="3cqZAo" node="3x" resolve="container" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
            </node>
            <node concept="3clFbT" id="3_" role="37wK5m">
              <uo k="s:originTrace" v="n:2597035710106934751" />
            </node>
            <node concept="3clFbT" id="3A" role="37wK5m">
              <uo k="s:originTrace" v="n:2597035710106934751" />
            </node>
            <node concept="3clFbT" id="3B" role="37wK5m">
              <property role="3clFbU" value="true" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
            </node>
          </node>
        </node>
        <node concept="37vLTG" id="3x" role="3clF46">
          <property role="TrG5h" value="container" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3uibUv" id="3I" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="3r" role="jymVt">
        <property role="1EzhhJ" value="false" />
        <property role="TrG5h" value="validateValue" />
        <property role="DiZV1" value="false" />
        <uo k="s:originTrace" v="n:2597035710106934751" />
        <node concept="3Tm1VV" id="3J" role="1B3o_S">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="10P_77" id="3K" role="3clF45">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="37vLTG" id="3L" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3Tqbb2" id="3Q" role="1tU5fm">
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="37vLTG" id="3M" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3uibUv" id="3R" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="37vLTG" id="3N" role="3clF46">
          <property role="TrG5h" value="checkingNodeContext" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3uibUv" id="3S" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="3clFbS" id="3O" role="3clF47">
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3cpWs8" id="3T" role="3cqZAp">
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="3cpWsn" id="3W" role="3cpWs9">
              <property role="TrG5h" value="result" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="10P_77" id="3X" role="1tU5fm">
                <uo k="s:originTrace" v="n:2597035710106934751" />
              </node>
              <node concept="1rXfSq" id="3Y" role="33vP2m">
                <ref role="37wK5l" node="3s" resolve="staticValidateProperty" />
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="37vLTw" id="3Z" role="37wK5m">
                  <ref role="3cqZAo" node="3L" resolve="node" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="2YIFZM" id="40" role="37wK5m">
                  <ref role="1Pybhc" to="i8bi:5IkW5anFfnn" resolve="SPropertyOperations" />
                  <ref role="37wK5l" to="i8bi:7xvVBHRhWnm" resolve="castString" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                  <node concept="37vLTw" id="41" role="37wK5m">
                    <ref role="3cqZAo" node="3M" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:2597035710106934751" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbJ" id="3U" role="3cqZAp">
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="3clFbS" id="42" role="3clFbx">
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="3clFbF" id="44" role="3cqZAp">
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="2OqwBi" id="45" role="3clFbG">
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                  <node concept="37vLTw" id="46" role="2Oq$k0">
                    <ref role="3cqZAo" node="3N" resolve="checkingNodeContext" />
                    <uo k="s:originTrace" v="n:2597035710106934751" />
                  </node>
                  <node concept="liA8E" id="47" role="2OqNvi">
                    <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                    <uo k="s:originTrace" v="n:2597035710106934751" />
                    <node concept="2ShNRf" id="48" role="37wK5m">
                      <uo k="s:originTrace" v="n:2597035710106934751" />
                      <node concept="1pGfFk" id="49" role="2ShVmc">
                        <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                        <uo k="s:originTrace" v="n:2597035710106934751" />
                        <node concept="Xl_RD" id="4a" role="37wK5m">
                          <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                          <uo k="s:originTrace" v="n:2597035710106934751" />
                        </node>
                        <node concept="Xl_RD" id="4b" role="37wK5m">
                          <property role="Xl_RC" value="2597035710106934753" />
                          <uo k="s:originTrace" v="n:2597035710106934751" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1Wc70l" id="43" role="3clFbw">
              <uo k="s:originTrace" v="n:2597035710106934751" />
              <node concept="3y3z36" id="4c" role="3uHU7w">
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="10Nm6u" id="4e" role="3uHU7w">
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
                <node concept="37vLTw" id="4f" role="3uHU7B">
                  <ref role="3cqZAo" node="3N" resolve="checkingNodeContext" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
              </node>
              <node concept="3fqX7Q" id="4d" role="3uHU7B">
                <uo k="s:originTrace" v="n:2597035710106934751" />
                <node concept="37vLTw" id="4g" role="3fr31v">
                  <ref role="3cqZAo" node="3W" resolve="result" />
                  <uo k="s:originTrace" v="n:2597035710106934751" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="3V" role="3cqZAp">
            <uo k="s:originTrace" v="n:2597035710106934751" />
            <node concept="37vLTw" id="4h" role="3clFbG">
              <ref role="3cqZAo" node="3W" resolve="result" />
              <uo k="s:originTrace" v="n:2597035710106934751" />
            </node>
          </node>
        </node>
        <node concept="2AHcQZ" id="3P" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
      </node>
      <node concept="2YIFZL" id="3s" role="jymVt">
        <property role="TrG5h" value="staticValidateProperty" />
        <uo k="s:originTrace" v="n:2597035710106934751" />
        <node concept="37vLTG" id="4i" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3Tqbb2" id="4n" role="1tU5fm">
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="37vLTG" id="4j" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2597035710106934751" />
          <node concept="3uibUv" id="4o" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            <uo k="s:originTrace" v="n:2597035710106934751" />
          </node>
        </node>
        <node concept="10P_77" id="4k" role="3clF45">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="3Tm6S6" id="4l" role="1B3o_S">
          <uo k="s:originTrace" v="n:2597035710106934751" />
        </node>
        <node concept="3clFbS" id="4m" role="3clF47">
          <uo k="s:originTrace" v="n:2597035710106934754" />
          <node concept="3cpWs6" id="4p" role="3cqZAp">
            <uo k="s:originTrace" v="n:2597035710106934755" />
            <node concept="22lmx$" id="4q" role="3cqZAk">
              <uo k="s:originTrace" v="n:3753348351247550738" />
              <node concept="22lmx$" id="4r" role="3uHU7B">
                <uo k="s:originTrace" v="n:3753348351247550739" />
                <node concept="22lmx$" id="4t" role="3uHU7B">
                  <uo k="s:originTrace" v="n:3753348351247550740" />
                  <node concept="3clFbC" id="4v" role="3uHU7B">
                    <uo k="s:originTrace" v="n:3753348351247550741" />
                    <node concept="37vLTw" id="4x" role="3uHU7B">
                      <ref role="3cqZAo" node="4j" resolve="propertyValue" />
                      <uo k="s:originTrace" v="n:3753348351247550753" />
                    </node>
                    <node concept="10Nm6u" id="4y" role="3uHU7w">
                      <uo k="s:originTrace" v="n:3753348351247550743" />
                    </node>
                  </node>
                  <node concept="2OqwBi" id="4w" role="3uHU7w">
                    <uo k="s:originTrace" v="n:3753348351247550789" />
                    <node concept="37vLTw" id="4z" role="2Oq$k0">
                      <ref role="3cqZAo" node="4j" resolve="propertyValue" />
                      <uo k="s:originTrace" v="n:3753348351247550754" />
                    </node>
                    <node concept="liA8E" id="4$" role="2OqNvi">
                      <ref role="37wK5l" to="wyt6:~String.isEmpty()" resolve="isEmpty" />
                      <uo k="s:originTrace" v="n:3753348351247550790" />
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="4u" role="3uHU7w">
                  <uo k="s:originTrace" v="n:3753348351247550805" />
                  <node concept="37vLTw" id="4_" role="2Oq$k0">
                    <ref role="3cqZAo" node="4j" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:3753348351247550756" />
                  </node>
                  <node concept="liA8E" id="4A" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.contains(java.lang.CharSequence)" resolve="contains" />
                    <uo k="s:originTrace" v="n:3753348351247550806" />
                    <node concept="Xl_RD" id="4B" role="37wK5m">
                      <property role="Xl_RC" value="${" />
                      <uo k="s:originTrace" v="n:3753348351247550807" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="2d3UOw" id="4s" role="3uHU7w">
                <uo k="s:originTrace" v="n:3753348351247550747" />
                <node concept="2YIFZM" id="4C" role="3uHU7B">
                  <ref role="1Pybhc" to="zdap:~StringUtil" resolve="StringUtil" />
                  <ref role="37wK5l" to="zdap:~StringUtil.parseInt(java.lang.String,int)" resolve="parseInt" />
                  <uo k="s:originTrace" v="n:3753348351247578195" />
                  <node concept="37vLTw" id="4E" role="37wK5m">
                    <ref role="3cqZAo" node="4j" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:3753348351247578196" />
                  </node>
                  <node concept="1ZRNhn" id="4F" role="37wK5m">
                    <uo k="s:originTrace" v="n:3753348351247578197" />
                    <node concept="3cmrfG" id="4G" role="2$L3a6">
                      <property role="3cmrfH" value="1" />
                      <uo k="s:originTrace" v="n:3753348351247578198" />
                    </node>
                  </node>
                </node>
                <node concept="3cmrfG" id="4D" role="3uHU7w">
                  <property role="3cmrfH" value="0" />
                  <uo k="s:originTrace" v="n:3753348351247550752" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="3t" role="1zkMxy">
        <ref role="3uigEE" to="79pm:~BasePropertyConstraintsDescriptor" resolve="BasePropertyConstraintsDescriptor" />
        <uo k="s:originTrace" v="n:2597035710106934751" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="4H">
    <property role="3GE5qa" value="Tasks" />
    <property role="TrG5h" value="BwfSubTaskDependency_Constraints" />
    <uo k="s:originTrace" v="n:2769948622284605888" />
    <node concept="3Tm1VV" id="4I" role="1B3o_S">
      <uo k="s:originTrace" v="n:2769948622284605888" />
    </node>
    <node concept="3uibUv" id="4J" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:2769948622284605888" />
    </node>
    <node concept="3clFbW" id="4K" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284605888" />
      <node concept="37vLTG" id="4N" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:2769948622284605888" />
        <node concept="3uibUv" id="4Q" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
      </node>
      <node concept="3cqZAl" id="4O" role="3clF45">
        <uo k="s:originTrace" v="n:2769948622284605888" />
      </node>
      <node concept="3clFbS" id="4P" role="3clF47">
        <uo k="s:originTrace" v="n:2769948622284605888" />
        <node concept="XkiVB" id="4R" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
          <node concept="1BaE9c" id="4T" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfSubTaskDependency$OB" />
            <uo k="s:originTrace" v="n:2769948622284605888" />
            <node concept="2YIFZM" id="4V" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:2769948622284605888" />
              <node concept="11gdke" id="4W" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
              </node>
              <node concept="11gdke" id="4X" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
              </node>
              <node concept="11gdke" id="4Y" role="37wK5m">
                <property role="11gdj1" value="2670d5989d5b49b8L" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
              </node>
              <node concept="Xl_RD" id="4Z" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfSubTaskDependency" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="4U" role="37wK5m">
            <ref role="3cqZAo" node="4N" resolve="initContext" />
            <uo k="s:originTrace" v="n:2769948622284605888" />
          </node>
        </node>
        <node concept="3clFbF" id="4S" role="3cqZAp">
          <uo k="s:originTrace" v="n:2769948622284605888" />
          <node concept="1rXfSq" id="50" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.record(jetbrains.mps.smodel.runtime.ReferenceConstraintsDescriptor)" resolve="record" />
            <uo k="s:originTrace" v="n:2769948622284605888" />
            <node concept="2ShNRf" id="51" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284605888" />
              <node concept="1pGfFk" id="52" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" node="54" resolve="BwfSubTaskDependency_Constraints.RD1" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
                <node concept="Xjq3P" id="53" role="37wK5m">
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="4L" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284605888" />
    </node>
    <node concept="312cEu" id="4M" role="jymVt">
      <property role="1EXbeo" value="true" />
      <property role="TrG5h" value="RD1" />
      <uo k="s:originTrace" v="n:2769948622284605888" />
      <node concept="3clFbW" id="54" role="jymVt">
        <uo k="s:originTrace" v="n:2769948622284605888" />
        <node concept="37vLTG" id="57" role="3clF46">
          <property role="TrG5h" value="container" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
          <node concept="3uibUv" id="5a" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284605888" />
          </node>
        </node>
        <node concept="3cqZAl" id="58" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
        <node concept="3clFbS" id="59" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284605888" />
          <node concept="XkiVB" id="5b" role="3cqZAp">
            <ref role="37wK5l" to="79pm:~BaseReferenceConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SReferenceLink,jetbrains.mps.smodel.runtime.ConstraintsDescriptor,boolean,boolean)" resolve="BaseReferenceConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284605888" />
            <node concept="1BaE9c" id="5c" role="37wK5m">
              <property role="1ouuDV" value="LINKS" />
              <property role="1BaxDp" value="target$btZ8" />
              <uo k="s:originTrace" v="n:2769948622284605888" />
              <node concept="2YIFZM" id="5g" role="1Bazha">
                <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getReferenceLink(long,long,long,long,java.lang.String)" resolve="getReferenceLink" />
                <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
                <uo k="s:originTrace" v="n:2769948622284605888" />
                <node concept="11gdke" id="5h" role="37wK5m">
                  <property role="11gdj1" value="698a8d22a10447a0L" />
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
                <node concept="11gdke" id="5i" role="37wK5m">
                  <property role="11gdj1" value="ba8d10e3ec237f13L" />
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
                <node concept="11gdke" id="5j" role="37wK5m">
                  <property role="11gdj1" value="2670d5989d5b49b8L" />
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
                <node concept="11gdke" id="5k" role="37wK5m">
                  <property role="11gdj1" value="2670d5989d5b49b9L" />
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
                <node concept="Xl_RD" id="5l" role="37wK5m">
                  <property role="Xl_RC" value="target" />
                  <uo k="s:originTrace" v="n:2769948622284605888" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="5d" role="37wK5m">
              <ref role="3cqZAo" node="57" resolve="container" />
              <uo k="s:originTrace" v="n:2769948622284605888" />
            </node>
            <node concept="3clFbT" id="5e" role="37wK5m">
              <property role="3clFbU" value="true" />
              <uo k="s:originTrace" v="n:2769948622284605888" />
            </node>
            <node concept="3clFbT" id="5f" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284605888" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="55" role="jymVt">
        <property role="1EzhhJ" value="false" />
        <property role="TrG5h" value="getScopeProvider" />
        <property role="DiZV1" value="false" />
        <uo k="s:originTrace" v="n:2769948622284605888" />
        <node concept="3Tm1VV" id="5m" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
        <node concept="3uibUv" id="5n" role="3clF45">
          <ref role="3uigEE" to="ze1i:~ReferenceScopeProvider" resolve="ReferenceScopeProvider" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
        <node concept="2AHcQZ" id="5o" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
        <node concept="3clFbS" id="5p" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284605888" />
          <node concept="3cpWs6" id="5r" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284605888" />
            <node concept="2YIFZM" id="5s" role="3cqZAk">
              <ref role="37wK5l" to="ze1i:~ReferenceScopeProvider.fromHierarchy(org.jetbrains.mps.openapi.language.SAbstractConcept,org.jetbrains.mps.openapi.model.SNodeReference)" resolve="fromHierarchy" />
              <ref role="1Pybhc" to="ze1i:~ReferenceScopeProvider" resolve="ReferenceScopeProvider" />
              <uo k="s:originTrace" v="n:2769948622284605893" />
              <node concept="35c_gC" id="5t" role="37wK5m">
                <ref role="35c_gD" to="8xvf:2pKPpytmA9P" resolve="BwfSubTask" />
                <uo k="s:originTrace" v="n:2769948622284605893" />
              </node>
              <node concept="2ShNRf" id="5u" role="37wK5m">
                <uo k="s:originTrace" v="n:2769948622284605893" />
                <node concept="1pGfFk" id="5v" role="2ShVmc">
                  <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                  <uo k="s:originTrace" v="n:2769948622284605893" />
                  <node concept="Xl_RD" id="5w" role="37wK5m">
                    <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                    <uo k="s:originTrace" v="n:2769948622284605893" />
                  </node>
                  <node concept="Xl_RD" id="5x" role="37wK5m">
                    <property role="Xl_RC" value="2769948622284605893" />
                    <uo k="s:originTrace" v="n:2769948622284605893" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="2AHcQZ" id="5q" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
          <uo k="s:originTrace" v="n:2769948622284605888" />
        </node>
      </node>
      <node concept="3uibUv" id="56" role="1zkMxy">
        <ref role="3uigEE" to="79pm:~BaseReferenceConstraintsDescriptor" resolve="BaseReferenceConstraintsDescriptor" />
        <uo k="s:originTrace" v="n:2769948622284605888" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="5y">
    <property role="3GE5qa" value="Tasks" />
    <property role="TrG5h" value="BwfSubTask_Constraints" />
    <uo k="s:originTrace" v="n:2769948622284761849" />
    <node concept="3Tm1VV" id="5z" role="1B3o_S">
      <uo k="s:originTrace" v="n:2769948622284761849" />
    </node>
    <node concept="3uibUv" id="5$" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:2769948622284761849" />
    </node>
    <node concept="3clFbW" id="5_" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284761849" />
      <node concept="37vLTG" id="5C" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:2769948622284761849" />
        <node concept="3uibUv" id="5F" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
      </node>
      <node concept="3cqZAl" id="5D" role="3clF45">
        <uo k="s:originTrace" v="n:2769948622284761849" />
      </node>
      <node concept="3clFbS" id="5E" role="3clF47">
        <uo k="s:originTrace" v="n:2769948622284761849" />
        <node concept="XkiVB" id="5G" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="1BaE9c" id="5I" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfSubTask$X" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="2YIFZM" id="5K" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="11gdke" id="5L" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
              </node>
              <node concept="11gdke" id="5M" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
              </node>
              <node concept="11gdke" id="5N" role="37wK5m">
                <property role="11gdj1" value="2670d5989d5a6275L" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
              </node>
              <node concept="Xl_RD" id="5O" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfSubTask" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="5J" role="37wK5m">
            <ref role="3cqZAo" node="5C" resolve="initContext" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="3clFbF" id="5H" role="3cqZAp">
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="1rXfSq" id="5P" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.record(jetbrains.mps.smodel.runtime.PropertyConstraintsDescriptor)" resolve="record" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="2ShNRf" id="5Q" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="1pGfFk" id="5R" role="2ShVmc">
                <ref role="37wK5l" node="5T" resolve="BwfSubTask_Constraints.Name_PD" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="Xjq3P" id="5S" role="37wK5m">
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="5A" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284761849" />
    </node>
    <node concept="312cEu" id="5B" role="jymVt">
      <property role="1EXbeo" value="true" />
      <property role="TrG5h" value="Name_PD" />
      <uo k="s:originTrace" v="n:2769948622284761849" />
      <node concept="3clFbW" id="5T" role="jymVt">
        <uo k="s:originTrace" v="n:2769948622284761849" />
        <node concept="3cqZAl" id="5X" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="3Tm1VV" id="5Y" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="3clFbS" id="5Z" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="XkiVB" id="61" role="3cqZAp">
            <ref role="37wK5l" to="79pm:~BasePropertyConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SProperty,jetbrains.mps.smodel.runtime.ConstraintsDescriptor,boolean,boolean,boolean)" resolve="BasePropertyConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="1BaE9c" id="62" role="37wK5m">
              <property role="1ouuDV" value="PROPS" />
              <property role="1BaxDp" value="name$MnvL" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="2YIFZM" id="67" role="1Bazha">
                <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getProperty(long,long,long,long,java.lang.String)" resolve="getProperty" />
                <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="11gdke" id="68" role="37wK5m">
                  <property role="11gdj1" value="ceab519525ea4f22L" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="11gdke" id="69" role="37wK5m">
                  <property role="11gdj1" value="9b92103b95ca8c0cL" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="11gdke" id="6a" role="37wK5m">
                  <property role="11gdj1" value="110396eaaa4L" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="11gdke" id="6b" role="37wK5m">
                  <property role="11gdj1" value="110396ec041L" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="Xl_RD" id="6c" role="37wK5m">
                  <property role="Xl_RC" value="name" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="63" role="37wK5m">
              <ref role="3cqZAo" node="60" resolve="container" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
            </node>
            <node concept="3clFbT" id="64" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761849" />
            </node>
            <node concept="3clFbT" id="65" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761849" />
            </node>
            <node concept="3clFbT" id="66" role="37wK5m">
              <property role="3clFbU" value="true" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
            </node>
          </node>
        </node>
        <node concept="37vLTG" id="60" role="3clF46">
          <property role="TrG5h" value="container" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3uibUv" id="6d" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="5U" role="jymVt">
        <property role="1EzhhJ" value="false" />
        <property role="TrG5h" value="validateValue" />
        <property role="DiZV1" value="false" />
        <uo k="s:originTrace" v="n:2769948622284761849" />
        <node concept="3Tm1VV" id="6e" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="10P_77" id="6f" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="37vLTG" id="6g" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3Tqbb2" id="6l" role="1tU5fm">
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="37vLTG" id="6h" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3uibUv" id="6m" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="37vLTG" id="6i" role="3clF46">
          <property role="TrG5h" value="checkingNodeContext" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3uibUv" id="6n" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="3clFbS" id="6j" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3cpWs8" id="6o" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="3cpWsn" id="6r" role="3cpWs9">
              <property role="TrG5h" value="result" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="10P_77" id="6s" role="1tU5fm">
                <uo k="s:originTrace" v="n:2769948622284761849" />
              </node>
              <node concept="1rXfSq" id="6t" role="33vP2m">
                <ref role="37wK5l" node="5V" resolve="staticValidateProperty" />
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="37vLTw" id="6u" role="37wK5m">
                  <ref role="3cqZAo" node="6g" resolve="node" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="2YIFZM" id="6v" role="37wK5m">
                  <ref role="1Pybhc" to="i8bi:5IkW5anFfnn" resolve="SPropertyOperations" />
                  <ref role="37wK5l" to="i8bi:7xvVBHRhWnm" resolve="castString" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                  <node concept="37vLTw" id="6w" role="37wK5m">
                    <ref role="3cqZAo" node="6h" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:2769948622284761849" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbJ" id="6p" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="3clFbS" id="6x" role="3clFbx">
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="3clFbF" id="6z" role="3cqZAp">
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="2OqwBi" id="6$" role="3clFbG">
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                  <node concept="37vLTw" id="6_" role="2Oq$k0">
                    <ref role="3cqZAo" node="6i" resolve="checkingNodeContext" />
                    <uo k="s:originTrace" v="n:2769948622284761849" />
                  </node>
                  <node concept="liA8E" id="6A" role="2OqNvi">
                    <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                    <uo k="s:originTrace" v="n:2769948622284761849" />
                    <node concept="2ShNRf" id="6B" role="37wK5m">
                      <uo k="s:originTrace" v="n:2769948622284761849" />
                      <node concept="1pGfFk" id="6C" role="2ShVmc">
                        <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                        <uo k="s:originTrace" v="n:2769948622284761849" />
                        <node concept="Xl_RD" id="6D" role="37wK5m">
                          <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                          <uo k="s:originTrace" v="n:2769948622284761849" />
                        </node>
                        <node concept="Xl_RD" id="6E" role="37wK5m">
                          <property role="Xl_RC" value="2769948622284761851" />
                          <uo k="s:originTrace" v="n:2769948622284761849" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1Wc70l" id="6y" role="3clFbw">
              <uo k="s:originTrace" v="n:2769948622284761849" />
              <node concept="3y3z36" id="6F" role="3uHU7w">
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="10Nm6u" id="6H" role="3uHU7w">
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
                <node concept="37vLTw" id="6I" role="3uHU7B">
                  <ref role="3cqZAo" node="6i" resolve="checkingNodeContext" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
              </node>
              <node concept="3fqX7Q" id="6G" role="3uHU7B">
                <uo k="s:originTrace" v="n:2769948622284761849" />
                <node concept="37vLTw" id="6J" role="3fr31v">
                  <ref role="3cqZAo" node="6r" resolve="result" />
                  <uo k="s:originTrace" v="n:2769948622284761849" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="6q" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761849" />
            <node concept="37vLTw" id="6K" role="3clFbG">
              <ref role="3cqZAo" node="6r" resolve="result" />
              <uo k="s:originTrace" v="n:2769948622284761849" />
            </node>
          </node>
        </node>
        <node concept="2AHcQZ" id="6k" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
      </node>
      <node concept="2YIFZL" id="5V" role="jymVt">
        <property role="TrG5h" value="staticValidateProperty" />
        <uo k="s:originTrace" v="n:2769948622284761849" />
        <node concept="37vLTG" id="6L" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3Tqbb2" id="6Q" role="1tU5fm">
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="37vLTG" id="6M" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2769948622284761849" />
          <node concept="3uibUv" id="6R" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            <uo k="s:originTrace" v="n:2769948622284761849" />
          </node>
        </node>
        <node concept="10P_77" id="6N" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="3Tm6S6" id="6O" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761849" />
        </node>
        <node concept="3clFbS" id="6P" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761852" />
          <node concept="3clFbF" id="6S" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761853" />
            <node concept="3fqX7Q" id="6T" role="3clFbG">
              <uo k="s:originTrace" v="n:2769948622284761857" />
              <node concept="2OqwBi" id="6U" role="3fr31v">
                <uo k="s:originTrace" v="n:2769948622284761858" />
                <node concept="37vLTw" id="6V" role="2Oq$k0">
                  <ref role="3cqZAo" node="6M" resolve="propertyValue" />
                  <uo k="s:originTrace" v="n:2769948622284761859" />
                </node>
                <node concept="liA8E" id="6W" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.contains(java.lang.CharSequence)" resolve="contains" />
                  <uo k="s:originTrace" v="n:2769948622284761860" />
                  <node concept="Xl_RD" id="6X" role="37wK5m">
                    <property role="Xl_RC" value=" " />
                    <uo k="s:originTrace" v="n:2769948622284761861" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="5W" role="1zkMxy">
        <ref role="3uigEE" to="79pm:~BasePropertyConstraintsDescriptor" resolve="BasePropertyConstraintsDescriptor" />
        <uo k="s:originTrace" v="n:2769948622284761849" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="6Y">
    <property role="3GE5qa" value="Libraries" />
    <property role="TrG5h" value="BwfTaskLibrary_Constraints" />
    <uo k="s:originTrace" v="n:1117643560963285901" />
    <node concept="3Tm1VV" id="6Z" role="1B3o_S">
      <uo k="s:originTrace" v="n:1117643560963285901" />
    </node>
    <node concept="3uibUv" id="70" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:1117643560963285901" />
    </node>
    <node concept="3clFbW" id="71" role="jymVt">
      <uo k="s:originTrace" v="n:1117643560963285901" />
      <node concept="37vLTG" id="74" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="3uibUv" id="77" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
        </node>
      </node>
      <node concept="3cqZAl" id="75" role="3clF45">
        <uo k="s:originTrace" v="n:1117643560963285901" />
      </node>
      <node concept="3clFbS" id="76" role="3clF47">
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="XkiVB" id="78" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
          <node concept="1BaE9c" id="7a" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfTaskLibrary$kP" />
            <uo k="s:originTrace" v="n:1117643560963285901" />
            <node concept="2YIFZM" id="7c" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:1117643560963285901" />
              <node concept="11gdke" id="7d" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:1117643560963285901" />
              </node>
              <node concept="11gdke" id="7e" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:1117643560963285901" />
              </node>
              <node concept="11gdke" id="7f" role="37wK5m">
                <property role="11gdj1" value="6565da114724ce92L" />
                <uo k="s:originTrace" v="n:1117643560963285901" />
              </node>
              <node concept="Xl_RD" id="7g" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfTaskLibrary" />
                <uo k="s:originTrace" v="n:1117643560963285901" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="7b" role="37wK5m">
            <ref role="3cqZAo" node="74" resolve="initContext" />
            <uo k="s:originTrace" v="n:1117643560963285901" />
          </node>
        </node>
        <node concept="3clFbF" id="79" role="3cqZAp">
          <uo k="s:originTrace" v="n:1117643560963285901" />
          <node concept="1rXfSq" id="7h" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.setCanBeParent(jetbrains.mps.smodel.runtime.ConstraintFunction)" resolve="setCanBeParent" />
            <uo k="s:originTrace" v="n:1117643560963285901" />
            <node concept="2ShNRf" id="7i" role="37wK5m">
              <uo k="s:originTrace" v="n:1117643560963285901" />
              <node concept="YeOm9" id="7j" role="2ShVmc">
                <uo k="s:originTrace" v="n:1117643560963285901" />
                <node concept="1Y3b0j" id="7k" role="YeSDq">
                  <property role="2bfB8j" value="true" />
                  <ref role="1Y3XeK" to="ze1i:~ConstraintFunction" resolve="ConstraintFunction" />
                  <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                  <uo k="s:originTrace" v="n:1117643560963285901" />
                  <node concept="3Tm1VV" id="7l" role="1B3o_S">
                    <uo k="s:originTrace" v="n:1117643560963285901" />
                  </node>
                  <node concept="3clFb_" id="7m" role="jymVt">
                    <property role="1EzhhJ" value="false" />
                    <property role="TrG5h" value="invoke" />
                    <property role="DiZV1" value="false" />
                    <property role="od$2w" value="false" />
                    <uo k="s:originTrace" v="n:1117643560963285901" />
                    <node concept="3Tm1VV" id="7p" role="1B3o_S">
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                    </node>
                    <node concept="2AHcQZ" id="7q" role="2AJF6D">
                      <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                    </node>
                    <node concept="3uibUv" id="7r" role="3clF45">
                      <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                    </node>
                    <node concept="37vLTG" id="7s" role="3clF46">
                      <property role="TrG5h" value="context" />
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                      <node concept="3uibUv" id="7v" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                      <node concept="2AHcQZ" id="7w" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                    </node>
                    <node concept="37vLTG" id="7t" role="3clF46">
                      <property role="TrG5h" value="checkingNodeContext" />
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                      <node concept="3uibUv" id="7x" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                      <node concept="2AHcQZ" id="7y" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="7u" role="3clF47">
                      <uo k="s:originTrace" v="n:1117643560963285901" />
                      <node concept="3cpWs8" id="7z" role="3cqZAp">
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                        <node concept="3cpWsn" id="7C" role="3cpWs9">
                          <property role="TrG5h" value="result" />
                          <uo k="s:originTrace" v="n:1117643560963285901" />
                          <node concept="10P_77" id="7D" role="1tU5fm">
                            <uo k="s:originTrace" v="n:1117643560963285901" />
                          </node>
                          <node concept="1rXfSq" id="7E" role="33vP2m">
                            <ref role="37wK5l" node="73" resolve="staticCanBeAParent" />
                            <uo k="s:originTrace" v="n:1117643560963285901" />
                            <node concept="2OqwBi" id="7F" role="37wK5m">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                              <node concept="37vLTw" id="7J" role="2Oq$k0">
                                <ref role="3cqZAo" node="7s" resolve="context" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                              <node concept="liA8E" id="7K" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getNode()" resolve="getNode" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="7G" role="37wK5m">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                              <node concept="37vLTw" id="7L" role="2Oq$k0">
                                <ref role="3cqZAo" node="7s" resolve="context" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                              <node concept="liA8E" id="7M" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildNode()" resolve="getChildNode" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="7H" role="37wK5m">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                              <node concept="37vLTw" id="7N" role="2Oq$k0">
                                <ref role="3cqZAo" node="7s" resolve="context" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                              <node concept="liA8E" id="7O" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getChildConcept()" resolve="getChildConcept" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                            </node>
                            <node concept="2OqwBi" id="7I" role="37wK5m">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                              <node concept="37vLTw" id="7P" role="2Oq$k0">
                                <ref role="3cqZAo" node="7s" resolve="context" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                              <node concept="liA8E" id="7Q" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~ConstraintContext_CanBeParent.getLink()" resolve="getLink" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="7$" role="3cqZAp">
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                      <node concept="3clFbJ" id="7_" role="3cqZAp">
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                        <node concept="3clFbS" id="7R" role="3clFbx">
                          <uo k="s:originTrace" v="n:1117643560963285901" />
                          <node concept="3clFbF" id="7T" role="3cqZAp">
                            <uo k="s:originTrace" v="n:1117643560963285901" />
                            <node concept="2OqwBi" id="7U" role="3clFbG">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                              <node concept="37vLTw" id="7V" role="2Oq$k0">
                                <ref role="3cqZAo" node="7t" resolve="checkingNodeContext" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                              </node>
                              <node concept="liA8E" id="7W" role="2OqNvi">
                                <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                                <uo k="s:originTrace" v="n:1117643560963285901" />
                                <node concept="1dyn4i" id="7X" role="37wK5m">
                                  <property role="1dyqJU" value="canBeParentBreakingPoint" />
                                  <uo k="s:originTrace" v="n:1117643560963285901" />
                                  <node concept="2ShNRf" id="7Y" role="1dyrYi">
                                    <uo k="s:originTrace" v="n:1117643560963285901" />
                                    <node concept="1pGfFk" id="7Z" role="2ShVmc">
                                      <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                                      <uo k="s:originTrace" v="n:1117643560963285901" />
                                      <node concept="Xl_RD" id="80" role="37wK5m">
                                        <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                                        <uo k="s:originTrace" v="n:1117643560963285901" />
                                      </node>
                                      <node concept="Xl_RD" id="81" role="37wK5m">
                                        <property role="Xl_RC" value="1227128029536580203" />
                                        <uo k="s:originTrace" v="n:1117643560963285901" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="1Wc70l" id="7S" role="3clFbw">
                          <uo k="s:originTrace" v="n:1117643560963285901" />
                          <node concept="3y3z36" id="82" role="3uHU7w">
                            <uo k="s:originTrace" v="n:1117643560963285901" />
                            <node concept="10Nm6u" id="84" role="3uHU7w">
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                            </node>
                            <node concept="37vLTw" id="85" role="3uHU7B">
                              <ref role="3cqZAo" node="7t" resolve="checkingNodeContext" />
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                            </node>
                          </node>
                          <node concept="3fqX7Q" id="83" role="3uHU7B">
                            <uo k="s:originTrace" v="n:1117643560963285901" />
                            <node concept="37vLTw" id="86" role="3fr31v">
                              <ref role="3cqZAo" node="7C" resolve="result" />
                              <uo k="s:originTrace" v="n:1117643560963285901" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbH" id="7A" role="3cqZAp">
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                      </node>
                      <node concept="3clFbF" id="7B" role="3cqZAp">
                        <uo k="s:originTrace" v="n:1117643560963285901" />
                        <node concept="37vLTw" id="87" role="3clFbG">
                          <ref role="3cqZAo" node="7C" resolve="result" />
                          <uo k="s:originTrace" v="n:1117643560963285901" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3uibUv" id="7n" role="2Ghqu4">
                    <ref role="3uigEE" to="ze1i:~ConstraintContext_CanBeParent" resolve="ConstraintContext_CanBeParent" />
                    <uo k="s:originTrace" v="n:1117643560963285901" />
                  </node>
                  <node concept="3uibUv" id="7o" role="2Ghqu4">
                    <ref role="3uigEE" to="wyt6:~Boolean" resolve="Boolean" />
                    <uo k="s:originTrace" v="n:1117643560963285901" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="72" role="jymVt">
      <uo k="s:originTrace" v="n:1117643560963285901" />
    </node>
    <node concept="2YIFZL" id="73" role="jymVt">
      <property role="TrG5h" value="staticCanBeAParent" />
      <uo k="s:originTrace" v="n:1117643560963285901" />
      <node concept="10P_77" id="88" role="3clF45">
        <uo k="s:originTrace" v="n:1117643560963285901" />
      </node>
      <node concept="3Tm6S6" id="89" role="1B3o_S">
        <uo k="s:originTrace" v="n:1117643560963285901" />
      </node>
      <node concept="3clFbS" id="8a" role="3clF47">
        <uo k="s:originTrace" v="n:1227128029536580204" />
        <node concept="3clFbF" id="8f" role="3cqZAp">
          <uo k="s:originTrace" v="n:1227128029536580205" />
          <node concept="22lmx$" id="8g" role="3clFbG">
            <uo k="s:originTrace" v="n:1227128029536580206" />
            <node concept="2OqwBi" id="8h" role="3uHU7w">
              <uo k="s:originTrace" v="n:1227128029536580207" />
              <node concept="37vLTw" id="8j" role="2Oq$k0">
                <ref role="3cqZAo" node="8d" resolve="childConcept" />
                <uo k="s:originTrace" v="n:1227128029536580225" />
              </node>
              <node concept="3O6GUB" id="8k" role="2OqNvi">
                <uo k="s:originTrace" v="n:1227128029536580209" />
                <node concept="chp4Y" id="8l" role="3QVz_e">
                  <ref role="cht4Q" to="8xvf:6l_Qx579wkR" resolve="BwfTaskLibraryDependency" />
                  <uo k="s:originTrace" v="n:1227128029536580210" />
                </node>
              </node>
            </node>
            <node concept="22lmx$" id="8i" role="3uHU7B">
              <uo k="s:originTrace" v="n:1227128029536580211" />
              <node concept="22lmx$" id="8m" role="3uHU7B">
                <uo k="s:originTrace" v="n:1227128029536580212" />
                <node concept="2OqwBi" id="8o" role="3uHU7B">
                  <uo k="s:originTrace" v="n:1227128029536580213" />
                  <node concept="37vLTw" id="8q" role="2Oq$k0">
                    <ref role="3cqZAo" node="8d" resolve="childConcept" />
                    <uo k="s:originTrace" v="n:1227128029536580226" />
                  </node>
                  <node concept="3O6GUB" id="8r" role="2OqNvi">
                    <uo k="s:originTrace" v="n:1227128029536580215" />
                    <node concept="chp4Y" id="8s" role="3QVz_e">
                      <ref role="cht4Q" to="8xvf:2pKPpytmA9N" resolve="BwfTask" />
                      <uo k="s:originTrace" v="n:1227128029536580216" />
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="8p" role="3uHU7w">
                  <uo k="s:originTrace" v="n:1227128029536580217" />
                  <node concept="37vLTw" id="8t" role="2Oq$k0">
                    <ref role="3cqZAo" node="8d" resolve="childConcept" />
                    <uo k="s:originTrace" v="n:1227128029536580227" />
                  </node>
                  <node concept="3O6GUB" id="8u" role="2OqNvi">
                    <uo k="s:originTrace" v="n:1227128029536580219" />
                    <node concept="chp4Y" id="8v" role="3QVz_e">
                      <ref role="cht4Q" to="8xvf:3rV3sBXcG6S" resolve="BwfTaskPart" />
                      <uo k="s:originTrace" v="n:1227128029536580220" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="8n" role="3uHU7w">
                <uo k="s:originTrace" v="n:1227128029536580221" />
                <node concept="37vLTw" id="8w" role="2Oq$k0">
                  <ref role="3cqZAo" node="8d" resolve="childConcept" />
                  <uo k="s:originTrace" v="n:1227128029536580228" />
                </node>
                <node concept="3O6GUB" id="8x" role="2OqNvi">
                  <uo k="s:originTrace" v="n:1227128029536580223" />
                  <node concept="chp4Y" id="8y" role="3QVz_e">
                    <ref role="cht4Q" to="8xvf:5YNybgUC_P8" resolve="BwfMacro" />
                    <uo k="s:originTrace" v="n:1227128029536580224" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="8b" role="3clF46">
        <property role="TrG5h" value="node" />
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="3uibUv" id="8z" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
        </node>
      </node>
      <node concept="37vLTG" id="8c" role="3clF46">
        <property role="TrG5h" value="childNode" />
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="3uibUv" id="8$" role="1tU5fm">
          <ref role="3uigEE" to="mhbf:~SNode" resolve="SNode" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
        </node>
      </node>
      <node concept="37vLTG" id="8d" role="3clF46">
        <property role="TrG5h" value="childConcept" />
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="3uibUv" id="8_" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SAbstractConcept" resolve="SAbstractConcept" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
        </node>
      </node>
      <node concept="37vLTG" id="8e" role="3clF46">
        <property role="TrG5h" value="link" />
        <uo k="s:originTrace" v="n:1117643560963285901" />
        <node concept="3uibUv" id="8A" role="1tU5fm">
          <ref role="3uigEE" to="c17a:~SContainmentLink" resolve="SContainmentLink" />
          <uo k="s:originTrace" v="n:1117643560963285901" />
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="8B">
    <property role="3GE5qa" value="Tasks" />
    <property role="TrG5h" value="BwfTask_Constraints" />
    <uo k="s:originTrace" v="n:2769948622284761820" />
    <node concept="3Tm1VV" id="8C" role="1B3o_S">
      <uo k="s:originTrace" v="n:2769948622284761820" />
    </node>
    <node concept="3uibUv" id="8D" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:2769948622284761820" />
    </node>
    <node concept="3clFbW" id="8E" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284761820" />
      <node concept="37vLTG" id="8H" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:2769948622284761820" />
        <node concept="3uibUv" id="8K" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
      </node>
      <node concept="3cqZAl" id="8I" role="3clF45">
        <uo k="s:originTrace" v="n:2769948622284761820" />
      </node>
      <node concept="3clFbS" id="8J" role="3clF47">
        <uo k="s:originTrace" v="n:2769948622284761820" />
        <node concept="XkiVB" id="8L" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="1BaE9c" id="8N" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="BwfTask$ZZ" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="2YIFZM" id="8P" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="11gdke" id="8Q" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
              </node>
              <node concept="11gdke" id="8R" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
              </node>
              <node concept="11gdke" id="8S" role="37wK5m">
                <property role="11gdj1" value="2670d5989d5a6273L" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
              </node>
              <node concept="Xl_RD" id="8T" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.BwfTask" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="8O" role="37wK5m">
            <ref role="3cqZAo" node="8H" resolve="initContext" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="3clFbF" id="8M" role="3cqZAp">
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="1rXfSq" id="8U" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.record(jetbrains.mps.smodel.runtime.PropertyConstraintsDescriptor)" resolve="record" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="2ShNRf" id="8V" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="1pGfFk" id="8W" role="2ShVmc">
                <ref role="37wK5l" node="8Y" resolve="BwfTask_Constraints.Name_PD" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="Xjq3P" id="8X" role="37wK5m">
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="8F" role="jymVt">
      <uo k="s:originTrace" v="n:2769948622284761820" />
    </node>
    <node concept="312cEu" id="8G" role="jymVt">
      <property role="1EXbeo" value="true" />
      <property role="TrG5h" value="Name_PD" />
      <uo k="s:originTrace" v="n:2769948622284761820" />
      <node concept="3clFbW" id="8Y" role="jymVt">
        <uo k="s:originTrace" v="n:2769948622284761820" />
        <node concept="3cqZAl" id="92" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="3Tm1VV" id="93" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="3clFbS" id="94" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="XkiVB" id="96" role="3cqZAp">
            <ref role="37wK5l" to="79pm:~BasePropertyConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SProperty,jetbrains.mps.smodel.runtime.ConstraintsDescriptor,boolean,boolean,boolean)" resolve="BasePropertyConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="1BaE9c" id="97" role="37wK5m">
              <property role="1ouuDV" value="PROPS" />
              <property role="1BaxDp" value="name$MnvL" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="2YIFZM" id="9c" role="1Bazha">
                <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getProperty(long,long,long,long,java.lang.String)" resolve="getProperty" />
                <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="11gdke" id="9d" role="37wK5m">
                  <property role="11gdj1" value="ceab519525ea4f22L" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="11gdke" id="9e" role="37wK5m">
                  <property role="11gdj1" value="9b92103b95ca8c0cL" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="11gdke" id="9f" role="37wK5m">
                  <property role="11gdj1" value="110396eaaa4L" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="11gdke" id="9g" role="37wK5m">
                  <property role="11gdj1" value="110396ec041L" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="Xl_RD" id="9h" role="37wK5m">
                  <property role="Xl_RC" value="name" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="98" role="37wK5m">
              <ref role="3cqZAo" node="95" resolve="container" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
            </node>
            <node concept="3clFbT" id="99" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761820" />
            </node>
            <node concept="3clFbT" id="9a" role="37wK5m">
              <uo k="s:originTrace" v="n:2769948622284761820" />
            </node>
            <node concept="3clFbT" id="9b" role="37wK5m">
              <property role="3clFbU" value="true" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
            </node>
          </node>
        </node>
        <node concept="37vLTG" id="95" role="3clF46">
          <property role="TrG5h" value="container" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3uibUv" id="9i" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="8Z" role="jymVt">
        <property role="1EzhhJ" value="false" />
        <property role="TrG5h" value="validateValue" />
        <property role="DiZV1" value="false" />
        <uo k="s:originTrace" v="n:2769948622284761820" />
        <node concept="3Tm1VV" id="9j" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="10P_77" id="9k" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="37vLTG" id="9l" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3Tqbb2" id="9q" role="1tU5fm">
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="37vLTG" id="9m" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3uibUv" id="9r" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="37vLTG" id="9n" role="3clF46">
          <property role="TrG5h" value="checkingNodeContext" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3uibUv" id="9s" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~CheckingNodeContext" resolve="CheckingNodeContext" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="3clFbS" id="9o" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3cpWs8" id="9t" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="3cpWsn" id="9w" role="3cpWs9">
              <property role="TrG5h" value="result" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="10P_77" id="9x" role="1tU5fm">
                <uo k="s:originTrace" v="n:2769948622284761820" />
              </node>
              <node concept="1rXfSq" id="9y" role="33vP2m">
                <ref role="37wK5l" node="90" resolve="staticValidateProperty" />
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="37vLTw" id="9z" role="37wK5m">
                  <ref role="3cqZAo" node="9l" resolve="node" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="2YIFZM" id="9$" role="37wK5m">
                  <ref role="1Pybhc" to="i8bi:5IkW5anFfnn" resolve="SPropertyOperations" />
                  <ref role="37wK5l" to="i8bi:7xvVBHRhWnm" resolve="castString" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                  <node concept="37vLTw" id="9_" role="37wK5m">
                    <ref role="3cqZAo" node="9m" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:2769948622284761820" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbJ" id="9u" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="3clFbS" id="9A" role="3clFbx">
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="3clFbF" id="9C" role="3cqZAp">
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="2OqwBi" id="9D" role="3clFbG">
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                  <node concept="37vLTw" id="9E" role="2Oq$k0">
                    <ref role="3cqZAo" node="9n" resolve="checkingNodeContext" />
                    <uo k="s:originTrace" v="n:2769948622284761820" />
                  </node>
                  <node concept="liA8E" id="9F" role="2OqNvi">
                    <ref role="37wK5l" to="ze1i:~CheckingNodeContext.setBreakingNode(org.jetbrains.mps.openapi.model.SNodeReference)" resolve="setBreakingNode" />
                    <uo k="s:originTrace" v="n:2769948622284761820" />
                    <node concept="2ShNRf" id="9G" role="37wK5m">
                      <uo k="s:originTrace" v="n:2769948622284761820" />
                      <node concept="1pGfFk" id="9H" role="2ShVmc">
                        <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                        <uo k="s:originTrace" v="n:2769948622284761820" />
                        <node concept="Xl_RD" id="9I" role="37wK5m">
                          <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                          <uo k="s:originTrace" v="n:2769948622284761820" />
                        </node>
                        <node concept="Xl_RD" id="9J" role="37wK5m">
                          <property role="Xl_RC" value="2769948622284761822" />
                          <uo k="s:originTrace" v="n:2769948622284761820" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="1Wc70l" id="9B" role="3clFbw">
              <uo k="s:originTrace" v="n:2769948622284761820" />
              <node concept="3y3z36" id="9K" role="3uHU7w">
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="10Nm6u" id="9M" role="3uHU7w">
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
                <node concept="37vLTw" id="9N" role="3uHU7B">
                  <ref role="3cqZAo" node="9n" resolve="checkingNodeContext" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
              </node>
              <node concept="3fqX7Q" id="9L" role="3uHU7B">
                <uo k="s:originTrace" v="n:2769948622284761820" />
                <node concept="37vLTw" id="9O" role="3fr31v">
                  <ref role="3cqZAo" node="9w" resolve="result" />
                  <uo k="s:originTrace" v="n:2769948622284761820" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="9v" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761820" />
            <node concept="37vLTw" id="9P" role="3clFbG">
              <ref role="3cqZAo" node="9w" resolve="result" />
              <uo k="s:originTrace" v="n:2769948622284761820" />
            </node>
          </node>
        </node>
        <node concept="2AHcQZ" id="9p" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
      </node>
      <node concept="2YIFZL" id="90" role="jymVt">
        <property role="TrG5h" value="staticValidateProperty" />
        <uo k="s:originTrace" v="n:2769948622284761820" />
        <node concept="37vLTG" id="9Q" role="3clF46">
          <property role="TrG5h" value="node" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3Tqbb2" id="9V" role="1tU5fm">
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="37vLTG" id="9R" role="3clF46">
          <property role="TrG5h" value="propertyValue" />
          <uo k="s:originTrace" v="n:2769948622284761820" />
          <node concept="3uibUv" id="9W" role="1tU5fm">
            <ref role="3uigEE" to="wyt6:~String" resolve="String" />
            <uo k="s:originTrace" v="n:2769948622284761820" />
          </node>
        </node>
        <node concept="10P_77" id="9S" role="3clF45">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="3Tm6S6" id="9T" role="1B3o_S">
          <uo k="s:originTrace" v="n:2769948622284761820" />
        </node>
        <node concept="3clFbS" id="9U" role="3clF47">
          <uo k="s:originTrace" v="n:2769948622284761823" />
          <node concept="3clFbF" id="9X" role="3cqZAp">
            <uo k="s:originTrace" v="n:2769948622284761824" />
            <node concept="1Wc70l" id="9Y" role="3clFbG">
              <uo k="s:originTrace" v="n:2769948622284761843" />
              <node concept="2YIFZM" id="9Z" role="3uHU7w">
                <ref role="37wK5l" to="h228:5M4a$b5iKoo" resolve="isName" />
                <ref role="1Pybhc" to="h228:5M4a$b5iKmT" resolve="XmlNameUtil" />
                <uo k="s:originTrace" v="n:2769948622284761847" />
                <node concept="37vLTw" id="a1" role="37wK5m">
                  <ref role="3cqZAo" node="9R" resolve="propertyValue" />
                  <uo k="s:originTrace" v="n:2769948622284761848" />
                </node>
              </node>
              <node concept="3fqX7Q" id="a0" role="3uHU7B">
                <uo k="s:originTrace" v="n:2769948622284761825" />
                <node concept="2OqwBi" id="a2" role="3fr31v">
                  <uo k="s:originTrace" v="n:2769948622284761830" />
                  <node concept="37vLTw" id="a3" role="2Oq$k0">
                    <ref role="3cqZAo" node="9R" resolve="propertyValue" />
                    <uo k="s:originTrace" v="n:2769948622284761827" />
                  </node>
                  <node concept="liA8E" id="a4" role="2OqNvi">
                    <ref role="37wK5l" to="wyt6:~String.contains(java.lang.CharSequence)" resolve="contains" />
                    <uo k="s:originTrace" v="n:2769948622284761838" />
                    <node concept="Xl_RD" id="a5" role="37wK5m">
                      <property role="Xl_RC" value=" " />
                      <uo k="s:originTrace" v="n:2769948622284761841" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="91" role="1zkMxy">
        <ref role="3uigEE" to="79pm:~BasePropertyConstraintsDescriptor" resolve="BasePropertyConstraintsDescriptor" />
        <uo k="s:originTrace" v="n:2769948622284761820" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="a6">
    <property role="TrG5h" value="ConstraintsAspectDescriptor" />
    <property role="3GE5qa" value="Constraints" />
    <node concept="3uibUv" id="a7" role="1zkMxy">
      <ref role="3uigEE" to="ze1i:~BaseConstraintsAspectDescriptor" resolve="BaseConstraintsAspectDescriptor" />
    </node>
    <node concept="3Tm1VV" id="a8" role="1B3o_S" />
    <node concept="3clFbW" id="a9" role="jymVt">
      <node concept="3cqZAl" id="ac" role="3clF45" />
      <node concept="3Tm1VV" id="ad" role="1B3o_S" />
      <node concept="3clFbS" id="ae" role="3clF47" />
    </node>
    <node concept="2tJIrI" id="aa" role="jymVt" />
    <node concept="3clFb_" id="ab" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getConstraints" />
      <property role="DiZV1" value="false" />
      <node concept="2AHcQZ" id="af" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
      <node concept="2AHcQZ" id="ag" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
      </node>
      <node concept="3Tm1VV" id="ah" role="1B3o_S" />
      <node concept="3uibUv" id="ai" role="3clF45">
        <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
      </node>
      <node concept="37vLTG" id="aj" role="3clF46">
        <property role="TrG5h" value="concept" />
        <node concept="3bZ5Sz" id="am" role="1tU5fm" />
        <node concept="2AHcQZ" id="an" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="ak" role="3clF46">
        <property role="TrG5h" value="context" />
        <node concept="3uibUv" id="ao" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
        </node>
        <node concept="2AHcQZ" id="ap" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="3clFbS" id="al" role="3clF47">
        <node concept="1_3QMa" id="aq" role="3cqZAp">
          <node concept="37vLTw" id="as" role="1_3QMn">
            <ref role="3cqZAo" node="aj" resolve="concept" />
          </node>
          <node concept="1pnPoh" id="at" role="1_3QMm">
            <node concept="3clFbS" id="aA" role="1pnPq1">
              <node concept="3cpWs6" id="aC" role="3cqZAp">
                <node concept="2ShNRf" id="aD" role="3cqZAk">
                  <node concept="1pGfFk" id="aE" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="4K" resolve="BwfSubTaskDependency_Constraints" />
                    <node concept="37vLTw" id="aF" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="aB" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:2pKPpytmOAS" resolve="BwfSubTaskDependency" />
            </node>
          </node>
          <node concept="1pnPoh" id="au" role="1_3QMm">
            <node concept="3clFbS" id="aG" role="1pnPq1">
              <node concept="3cpWs6" id="aI" role="3cqZAp">
                <node concept="2ShNRf" id="aJ" role="3cqZAk">
                  <node concept="1pGfFk" id="aK" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="8E" resolve="BwfTask_Constraints" />
                    <node concept="37vLTw" id="aL" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="aH" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:2pKPpytmA9N" resolve="BwfTask" />
            </node>
          </node>
          <node concept="1pnPoh" id="av" role="1_3QMm">
            <node concept="3clFbS" id="aM" role="1pnPq1">
              <node concept="3cpWs6" id="aO" role="3cqZAp">
                <node concept="2ShNRf" id="aP" role="3cqZAk">
                  <node concept="1pGfFk" id="aQ" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="5_" resolve="BwfSubTask_Constraints" />
                    <node concept="37vLTw" id="aR" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="aN" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:2pKPpytmA9P" resolve="BwfSubTask" />
            </node>
          </node>
          <node concept="1pnPoh" id="aw" role="1_3QMm">
            <node concept="3clFbS" id="aS" role="1pnPq1">
              <node concept="3cpWs6" id="aU" role="3cqZAp">
                <node concept="2ShNRf" id="aV" role="3cqZAk">
                  <node concept="1pGfFk" id="aW" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="71" resolve="BwfTaskLibrary_Constraints" />
                    <node concept="37vLTw" id="aX" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="aT" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:6l_Qx579cUi" resolve="BwfTaskLibrary" />
            </node>
          </node>
          <node concept="1pnPoh" id="ax" role="1_3QMm">
            <node concept="3clFbS" id="aY" role="1pnPq1">
              <node concept="3cpWs6" id="b0" role="3cqZAp">
                <node concept="2ShNRf" id="b1" role="3cqZAk">
                  <node concept="1pGfFk" id="b2" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="3" resolve="BwfFileSet_Constraints" />
                    <node concept="37vLTw" id="b3" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="aZ" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:6S1jmf0vFOr" resolve="BwfFileSet" />
            </node>
          </node>
          <node concept="1pnPoh" id="ay" role="1_3QMm">
            <node concept="3clFbS" id="b4" role="1pnPq1">
              <node concept="3cpWs6" id="b6" role="3cqZAp">
                <node concept="2ShNRf" id="b7" role="3cqZAk">
                  <node concept="1pGfFk" id="b8" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="1y" resolve="BwfJavaClassPath_Constraints" />
                    <node concept="37vLTw" id="b9" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="b5" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:5KZfyKsVu1R" resolve="BwfJavaClassPath" />
            </node>
          </node>
          <node concept="1pnPoh" id="az" role="1_3QMm">
            <node concept="3clFbS" id="ba" role="1pnPq1">
              <node concept="3cpWs6" id="bc" role="3cqZAp">
                <node concept="2ShNRf" id="bd" role="3cqZAk">
                  <node concept="1pGfFk" id="be" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="cw" resolve="XmlForeignRefValue_Constraints" />
                    <node concept="37vLTw" id="bf" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="bb" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:AbdozcomNa" resolve="XmlForeignRefValue" />
            </node>
          </node>
          <node concept="1pnPoh" id="a$" role="1_3QMm">
            <node concept="3clFbS" id="bg" role="1pnPq1">
              <node concept="3cpWs6" id="bi" role="3cqZAp">
                <node concept="2ShNRf" id="bj" role="3cqZAk">
                  <node concept="1pGfFk" id="bk" role="2ShVmc">
                    <property role="373rjd" value="true" />
                    <ref role="37wK5l" node="36" resolve="BwfParallel_Constraints" />
                    <node concept="37vLTw" id="bl" role="37wK5m">
                      <ref role="3cqZAo" node="ak" resolve="context" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3gn64h" id="bh" role="1pnPq6">
              <ref role="3gnhBz" to="8xvf:2QZoaBm_HaK" resolve="BwfParallel" />
            </node>
          </node>
          <node concept="3clFbS" id="a_" role="1prKM_" />
        </node>
        <node concept="3cpWs6" id="ar" role="3cqZAp">
          <node concept="10Nm6u" id="bm" role="3cqZAk" />
        </node>
      </node>
    </node>
  </node>
  <node concept="39dXUE" id="bn">
    <node concept="39e2AJ" id="bo" role="39e2AI">
      <property role="39e3Y2" value="constraintClass" />
      <node concept="39e2AG" id="br" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:6S1jmf0x7nU" resolve="BwfFileSet_Constraints" />
        <node concept="385nmt" id="bz" role="385vvn">
          <property role="385vuF" value="BwfFileSet_Constraints" />
          <node concept="3u3nmq" id="b_" role="385v07">
            <property role="3u3nmv" value="7926701909975791098" />
          </node>
        </node>
        <node concept="39e2AT" id="b$" role="39e2AY">
          <ref role="39e2AS" node="0" resolve="BwfFileSet_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bs" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:6S1jmf0x_GP" resolve="BwfJavaClassPath_Constraints" />
        <node concept="385nmt" id="bA" role="385vvn">
          <property role="385vuF" value="BwfJavaClassPath_Constraints" />
          <node concept="3u3nmq" id="bC" role="385v07">
            <property role="3u3nmv" value="7926701909975915317" />
          </node>
        </node>
        <node concept="39e2AT" id="bB" role="39e2AY">
          <ref role="39e2AS" node="1v" resolve="BwfJavaClassPath_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bt" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2gaxzvTVpRv" resolve="BwfParallel_Constraints" />
        <node concept="385nmt" id="bD" role="385vvn">
          <property role="385vuF" value="BwfParallel_Constraints" />
          <node concept="3u3nmq" id="bF" role="385v07">
            <property role="3u3nmv" value="2597035710106934751" />
          </node>
        </node>
        <node concept="39e2AT" id="bE" role="39e2AY">
          <ref role="39e2AS" node="33" resolve="BwfParallel_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bu" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytmOB0" resolve="BwfSubTaskDependency_Constraints" />
        <node concept="385nmt" id="bG" role="385vvn">
          <property role="385vuF" value="BwfSubTaskDependency_Constraints" />
          <node concept="3u3nmq" id="bI" role="385v07">
            <property role="3u3nmv" value="2769948622284605888" />
          </node>
        </node>
        <node concept="39e2AT" id="bH" role="39e2AY">
          <ref role="39e2AS" node="4H" resolve="BwfSubTaskDependency_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bv" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytnqFT" resolve="BwfSubTask_Constraints" />
        <node concept="385nmt" id="bJ" role="385vvn">
          <property role="385vuF" value="BwfSubTask_Constraints" />
          <node concept="3u3nmq" id="bL" role="385v07">
            <property role="3u3nmv" value="2769948622284761849" />
          </node>
        </node>
        <node concept="39e2AT" id="bK" role="39e2AY">
          <ref role="39e2AS" node="5y" resolve="BwfSubTask_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bw" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:Y2EImGI2ed" resolve="BwfTaskLibrary_Constraints" />
        <node concept="385nmt" id="bM" role="385vvn">
          <property role="385vuF" value="BwfTaskLibrary_Constraints" />
          <node concept="3u3nmq" id="bO" role="385v07">
            <property role="3u3nmv" value="1117643560963285901" />
          </node>
        </node>
        <node concept="39e2AT" id="bN" role="39e2AY">
          <ref role="39e2AS" node="6Y" resolve="BwfTaskLibrary_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bx" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytnqFs" resolve="BwfTask_Constraints" />
        <node concept="385nmt" id="bP" role="385vvn">
          <property role="385vuF" value="BwfTask_Constraints" />
          <node concept="3u3nmq" id="bR" role="385v07">
            <property role="3u3nmv" value="2769948622284761820" />
          </node>
        </node>
        <node concept="39e2AT" id="bQ" role="39e2AY">
          <ref role="39e2AS" node="8B" resolve="BwfTask_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="by" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:7Fhemu9R1LP" resolve="XmlForeignRefValue_Constraints" />
        <node concept="385nmt" id="bS" role="385vvn">
          <property role="385vuF" value="XmlForeignRefValue_Constraints" />
          <node concept="3u3nmq" id="bU" role="385v07">
            <property role="3u3nmv" value="8849917859617053813" />
          </node>
        </node>
        <node concept="39e2AT" id="bT" role="39e2AY">
          <ref role="39e2AS" node="ct" resolve="XmlForeignRefValue_Constraints" />
        </node>
      </node>
    </node>
    <node concept="39e2AJ" id="bp" role="39e2AI">
      <property role="39e3Y2" value="constraintClassCons" />
      <node concept="39e2AG" id="bV" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:6S1jmf0x7nU" resolve="BwfFileSet_Constraints" />
        <node concept="385nmt" id="c3" role="385vvn">
          <property role="385vuF" value="BwfFileSet_Constraints" />
          <node concept="3u3nmq" id="c5" role="385v07">
            <property role="3u3nmv" value="7926701909975791098" />
          </node>
        </node>
        <node concept="39e2AT" id="c4" role="39e2AY">
          <ref role="39e2AS" node="3" resolve="BwfFileSet_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bW" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:6S1jmf0x_GP" resolve="BwfJavaClassPath_Constraints" />
        <node concept="385nmt" id="c6" role="385vvn">
          <property role="385vuF" value="BwfJavaClassPath_Constraints" />
          <node concept="3u3nmq" id="c8" role="385v07">
            <property role="3u3nmv" value="7926701909975915317" />
          </node>
        </node>
        <node concept="39e2AT" id="c7" role="39e2AY">
          <ref role="39e2AS" node="1y" resolve="BwfJavaClassPath_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bX" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2gaxzvTVpRv" resolve="BwfParallel_Constraints" />
        <node concept="385nmt" id="c9" role="385vvn">
          <property role="385vuF" value="BwfParallel_Constraints" />
          <node concept="3u3nmq" id="cb" role="385v07">
            <property role="3u3nmv" value="2597035710106934751" />
          </node>
        </node>
        <node concept="39e2AT" id="ca" role="39e2AY">
          <ref role="39e2AS" node="36" resolve="BwfParallel_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bY" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytmOB0" resolve="BwfSubTaskDependency_Constraints" />
        <node concept="385nmt" id="cc" role="385vvn">
          <property role="385vuF" value="BwfSubTaskDependency_Constraints" />
          <node concept="3u3nmq" id="ce" role="385v07">
            <property role="3u3nmv" value="2769948622284605888" />
          </node>
        </node>
        <node concept="39e2AT" id="cd" role="39e2AY">
          <ref role="39e2AS" node="4K" resolve="BwfSubTaskDependency_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="bZ" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytnqFT" resolve="BwfSubTask_Constraints" />
        <node concept="385nmt" id="cf" role="385vvn">
          <property role="385vuF" value="BwfSubTask_Constraints" />
          <node concept="3u3nmq" id="ch" role="385v07">
            <property role="3u3nmv" value="2769948622284761849" />
          </node>
        </node>
        <node concept="39e2AT" id="cg" role="39e2AY">
          <ref role="39e2AS" node="5_" resolve="BwfSubTask_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="c0" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:Y2EImGI2ed" resolve="BwfTaskLibrary_Constraints" />
        <node concept="385nmt" id="ci" role="385vvn">
          <property role="385vuF" value="BwfTaskLibrary_Constraints" />
          <node concept="3u3nmq" id="ck" role="385v07">
            <property role="3u3nmv" value="1117643560963285901" />
          </node>
        </node>
        <node concept="39e2AT" id="cj" role="39e2AY">
          <ref role="39e2AS" node="71" resolve="BwfTaskLibrary_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="c1" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:2pKPpytnqFs" resolve="BwfTask_Constraints" />
        <node concept="385nmt" id="cl" role="385vvn">
          <property role="385vuF" value="BwfTask_Constraints" />
          <node concept="3u3nmq" id="cn" role="385v07">
            <property role="3u3nmv" value="2769948622284761820" />
          </node>
        </node>
        <node concept="39e2AT" id="cm" role="39e2AY">
          <ref role="39e2AS" node="8E" resolve="BwfTask_Constraints" />
        </node>
      </node>
      <node concept="39e2AG" id="c2" role="39e3Y0">
        <ref role="39e2AK" to="fu7b:7Fhemu9R1LP" resolve="XmlForeignRefValue_Constraints" />
        <node concept="385nmt" id="co" role="385vvn">
          <property role="385vuF" value="XmlForeignRefValue_Constraints" />
          <node concept="3u3nmq" id="cq" role="385v07">
            <property role="3u3nmv" value="8849917859617053813" />
          </node>
        </node>
        <node concept="39e2AT" id="cp" role="39e2AY">
          <ref role="39e2AS" node="cw" resolve="XmlForeignRefValue_Constraints" />
        </node>
      </node>
    </node>
    <node concept="39e2AJ" id="bq" role="39e2AI">
      <property role="39e3Y2" value="aspectDescriptorClass" />
      <node concept="39e2AG" id="cr" role="39e3Y0">
        <property role="2mV_xN" value="true" />
        <node concept="39e2AT" id="cs" role="39e2AY">
          <ref role="39e2AS" node="a6" resolve="ConstraintsAspectDescriptor" />
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="ct">
    <property role="3GE5qa" value="xml" />
    <property role="TrG5h" value="XmlForeignRefValue_Constraints" />
    <uo k="s:originTrace" v="n:8849917859617053813" />
    <node concept="3Tm1VV" id="cu" role="1B3o_S">
      <uo k="s:originTrace" v="n:8849917859617053813" />
    </node>
    <node concept="3uibUv" id="cv" role="1zkMxy">
      <ref role="3uigEE" to="79pm:~BaseConstraintsDescriptor" resolve="BaseConstraintsDescriptor" />
      <uo k="s:originTrace" v="n:8849917859617053813" />
    </node>
    <node concept="3clFbW" id="cw" role="jymVt">
      <uo k="s:originTrace" v="n:8849917859617053813" />
      <node concept="37vLTG" id="cz" role="3clF46">
        <property role="TrG5h" value="initContext" />
        <uo k="s:originTrace" v="n:8849917859617053813" />
        <node concept="3uibUv" id="cA" role="1tU5fm">
          <ref role="3uigEE" to="ze1i:~ConstraintsDescriptorInitContext" resolve="ConstraintsDescriptorInitContext" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
      </node>
      <node concept="3cqZAl" id="c$" role="3clF45">
        <uo k="s:originTrace" v="n:8849917859617053813" />
      </node>
      <node concept="3clFbS" id="c_" role="3clF47">
        <uo k="s:originTrace" v="n:8849917859617053813" />
        <node concept="XkiVB" id="cB" role="3cqZAp">
          <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SAbstractConcept,jetbrains.mps.smodel.runtime.ConstraintsDescriptorInitContext)" resolve="BaseConstraintsDescriptor" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
          <node concept="1BaE9c" id="cD" role="37wK5m">
            <property role="1ouuDV" value="CONCEPTS" />
            <property role="1BaxDp" value="XmlForeignRefValue$54" />
            <uo k="s:originTrace" v="n:8849917859617053813" />
            <node concept="2YIFZM" id="cF" role="1Bazha">
              <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
              <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getConcept(long,long,long,java.lang.String)" resolve="getConcept" />
              <uo k="s:originTrace" v="n:8849917859617053813" />
              <node concept="11gdke" id="cG" role="37wK5m">
                <property role="11gdj1" value="698a8d22a10447a0L" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
              </node>
              <node concept="11gdke" id="cH" role="37wK5m">
                <property role="11gdj1" value="ba8d10e3ec237f13L" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
              </node>
              <node concept="11gdke" id="cI" role="37wK5m">
                <property role="11gdj1" value="98b3588cc616ccaL" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
              </node>
              <node concept="Xl_RD" id="cJ" role="37wK5m">
                <property role="Xl_RC" value="jetbrains.mps.build.workflow.structure.XmlForeignRefValue" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="cE" role="37wK5m">
            <ref role="3cqZAo" node="cz" resolve="initContext" />
            <uo k="s:originTrace" v="n:8849917859617053813" />
          </node>
        </node>
        <node concept="3clFbF" id="cC" role="3cqZAp">
          <uo k="s:originTrace" v="n:8849917859617053813" />
          <node concept="1rXfSq" id="cK" role="3clFbG">
            <ref role="37wK5l" to="79pm:~BaseConstraintsDescriptor.record(jetbrains.mps.smodel.runtime.ReferenceConstraintsDescriptor)" resolve="record" />
            <uo k="s:originTrace" v="n:8849917859617053813" />
            <node concept="2ShNRf" id="cL" role="37wK5m">
              <uo k="s:originTrace" v="n:8849917859617053813" />
              <node concept="1pGfFk" id="cM" role="2ShVmc">
                <property role="373rjd" value="true" />
                <ref role="37wK5l" node="cO" resolve="XmlForeignRefValue_Constraints.RD1" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
                <node concept="Xjq3P" id="cN" role="37wK5m">
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="cx" role="jymVt">
      <uo k="s:originTrace" v="n:8849917859617053813" />
    </node>
    <node concept="312cEu" id="cy" role="jymVt">
      <property role="1EXbeo" value="true" />
      <property role="TrG5h" value="RD1" />
      <uo k="s:originTrace" v="n:8849917859617053813" />
      <node concept="3clFbW" id="cO" role="jymVt">
        <uo k="s:originTrace" v="n:8849917859617053813" />
        <node concept="37vLTG" id="cR" role="3clF46">
          <property role="TrG5h" value="container" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
          <node concept="3uibUv" id="cU" role="1tU5fm">
            <ref role="3uigEE" to="ze1i:~ConstraintsDescriptor" resolve="ConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:8849917859617053813" />
          </node>
        </node>
        <node concept="3cqZAl" id="cS" role="3clF45">
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
        <node concept="3clFbS" id="cT" role="3clF47">
          <uo k="s:originTrace" v="n:8849917859617053813" />
          <node concept="XkiVB" id="cV" role="3cqZAp">
            <ref role="37wK5l" to="79pm:~BaseReferenceConstraintsDescriptor.&lt;init&gt;(org.jetbrains.mps.openapi.language.SReferenceLink,jetbrains.mps.smodel.runtime.ConstraintsDescriptor,boolean,boolean)" resolve="BaseReferenceConstraintsDescriptor" />
            <uo k="s:originTrace" v="n:8849917859617053813" />
            <node concept="1BaE9c" id="cW" role="37wK5m">
              <property role="1ouuDV" value="LINKS" />
              <property role="1BaxDp" value="target$L6dC" />
              <uo k="s:originTrace" v="n:8849917859617053813" />
              <node concept="2YIFZM" id="d0" role="1Bazha">
                <ref role="37wK5l" to="2k9e:~MetaAdapterFactory.getReferenceLink(long,long,long,long,java.lang.String)" resolve="getReferenceLink" />
                <ref role="1Pybhc" to="2k9e:~MetaAdapterFactory" resolve="MetaAdapterFactory" />
                <uo k="s:originTrace" v="n:8849917859617053813" />
                <node concept="11gdke" id="d1" role="37wK5m">
                  <property role="11gdj1" value="698a8d22a10447a0L" />
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
                <node concept="11gdke" id="d2" role="37wK5m">
                  <property role="11gdj1" value="ba8d10e3ec237f13L" />
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
                <node concept="11gdke" id="d3" role="37wK5m">
                  <property role="11gdj1" value="98b3588cc616ccaL" />
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
                <node concept="11gdke" id="d4" role="37wK5m">
                  <property role="11gdj1" value="98b3588cc616ccbL" />
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
                <node concept="Xl_RD" id="d5" role="37wK5m">
                  <property role="Xl_RC" value="target" />
                  <uo k="s:originTrace" v="n:8849917859617053813" />
                </node>
              </node>
            </node>
            <node concept="37vLTw" id="cX" role="37wK5m">
              <ref role="3cqZAo" node="cR" resolve="container" />
              <uo k="s:originTrace" v="n:8849917859617053813" />
            </node>
            <node concept="3clFbT" id="cY" role="37wK5m">
              <property role="3clFbU" value="true" />
              <uo k="s:originTrace" v="n:8849917859617053813" />
            </node>
            <node concept="3clFbT" id="cZ" role="37wK5m">
              <uo k="s:originTrace" v="n:8849917859617053813" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="cP" role="jymVt">
        <property role="1EzhhJ" value="false" />
        <property role="TrG5h" value="getScopeProvider" />
        <property role="DiZV1" value="false" />
        <uo k="s:originTrace" v="n:8849917859617053813" />
        <node concept="3Tm1VV" id="d6" role="1B3o_S">
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
        <node concept="3uibUv" id="d7" role="3clF45">
          <ref role="3uigEE" to="ze1i:~ReferenceScopeProvider" resolve="ReferenceScopeProvider" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
        <node concept="2AHcQZ" id="d8" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
        <node concept="3clFbS" id="d9" role="3clF47">
          <uo k="s:originTrace" v="n:8849917859617053813" />
          <node concept="3cpWs6" id="db" role="3cqZAp">
            <uo k="s:originTrace" v="n:8849917859617053813" />
            <node concept="2ShNRf" id="dc" role="3cqZAk">
              <uo k="s:originTrace" v="n:8849917859617053818" />
              <node concept="YeOm9" id="dd" role="2ShVmc">
                <uo k="s:originTrace" v="n:8849917859617053818" />
                <node concept="1Y3b0j" id="de" role="YeSDq">
                  <property role="2bfB8j" value="true" />
                  <ref role="37wK5l" to="79pl:~BaseScopeProvider.&lt;init&gt;()" resolve="BaseScopeProvider" />
                  <ref role="1Y3XeK" to="79pl:~BaseScopeProvider" resolve="BaseScopeProvider" />
                  <uo k="s:originTrace" v="n:8849917859617053818" />
                  <node concept="3Tm1VV" id="df" role="1B3o_S">
                    <uo k="s:originTrace" v="n:8849917859617053818" />
                  </node>
                  <node concept="3clFb_" id="dg" role="jymVt">
                    <property role="TrG5h" value="getSearchScopeValidatorNode" />
                    <uo k="s:originTrace" v="n:8849917859617053818" />
                    <node concept="3Tm1VV" id="di" role="1B3o_S">
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                    <node concept="3uibUv" id="dj" role="3clF45">
                      <ref role="3uigEE" to="mhbf:~SNodeReference" resolve="SNodeReference" />
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                    <node concept="3clFbS" id="dk" role="3clF47">
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                      <node concept="3cpWs6" id="dm" role="3cqZAp">
                        <uo k="s:originTrace" v="n:8849917859617053818" />
                        <node concept="2ShNRf" id="dn" role="3cqZAk">
                          <uo k="s:originTrace" v="n:8849917859617053818" />
                          <node concept="1pGfFk" id="do" role="2ShVmc">
                            <ref role="37wK5l" to="w1kc:~SNodePointer.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="SNodePointer" />
                            <uo k="s:originTrace" v="n:8849917859617053818" />
                            <node concept="Xl_RD" id="dp" role="37wK5m">
                              <property role="Xl_RC" value="r:8c3c79a2-2377-4680-a62f-78d39fdded56(jetbrains.mps.build.workflow.constraints)" />
                              <uo k="s:originTrace" v="n:8849917859617053818" />
                            </node>
                            <node concept="Xl_RD" id="dq" role="37wK5m">
                              <property role="Xl_RC" value="8849917859617053818" />
                              <uo k="s:originTrace" v="n:8849917859617053818" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="2AHcQZ" id="dl" role="2AJF6D">
                      <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                  </node>
                  <node concept="3clFb_" id="dh" role="jymVt">
                    <property role="TrG5h" value="createScope" />
                    <uo k="s:originTrace" v="n:8849917859617053818" />
                    <node concept="3Tm1VV" id="dr" role="1B3o_S">
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                    <node concept="3uibUv" id="ds" role="3clF45">
                      <ref role="3uigEE" to="35tq:~Scope" resolve="Scope" />
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                    <node concept="37vLTG" id="dt" role="3clF46">
                      <property role="TrG5h" value="_context" />
                      <property role="3TUv4t" value="true" />
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                      <node concept="3uibUv" id="dw" role="1tU5fm">
                        <ref role="3uigEE" to="ze1i:~ReferenceConstraintsContext" resolve="ReferenceConstraintsContext" />
                        <uo k="s:originTrace" v="n:8849917859617053818" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="du" role="3clF47">
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                      <node concept="3SKdUt" id="dx" role="3cqZAp">
                        <uo k="s:originTrace" v="n:8849917859617058133" />
                        <node concept="1PaTwC" id="dz" role="1aUNEU">
                          <uo k="s:originTrace" v="n:8849917859617058134" />
                          <node concept="3oM_SD" id="d$" role="1PaTwD">
                            <property role="3oM_SC" value="limit" />
                            <uo k="s:originTrace" v="n:8849917859617058135" />
                          </node>
                          <node concept="3oM_SD" id="d_" role="1PaTwD">
                            <property role="3oM_SC" value="to" />
                            <uo k="s:originTrace" v="n:8849917859617058243" />
                          </node>
                          <node concept="3oM_SD" id="dA" role="1PaTwD">
                            <property role="3oM_SC" value="nodes" />
                            <uo k="s:originTrace" v="n:8849917859617058247" />
                          </node>
                          <node concept="3oM_SD" id="dB" role="1PaTwD">
                            <property role="3oM_SC" value="in" />
                            <uo k="s:originTrace" v="n:8849917859617058264" />
                          </node>
                          <node concept="3oM_SD" id="dC" role="1PaTwD">
                            <property role="3oM_SC" value="same" />
                            <uo k="s:originTrace" v="n:8849917859617058270" />
                          </node>
                          <node concept="3oM_SD" id="dD" role="1PaTwD">
                            <property role="3oM_SC" value="root" />
                            <uo k="s:originTrace" v="n:8849917859617058289" />
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="dy" role="3cqZAp">
                        <uo k="s:originTrace" v="n:8849917859617054804" />
                        <node concept="2YIFZM" id="dE" role="3clFbG">
                          <ref role="37wK5l" to="o8zo:3jEbQoczdCs" resolve="forResolvableElements" />
                          <ref role="1Pybhc" to="o8zo:4IP40Bi3e_R" resolve="ListScope" />
                          <uo k="s:originTrace" v="n:8849917859617055151" />
                          <node concept="2OqwBi" id="dF" role="37wK5m">
                            <uo k="s:originTrace" v="n:8849917859617057218" />
                            <node concept="2OqwBi" id="dG" role="2Oq$k0">
                              <uo k="s:originTrace" v="n:8849917859617056024" />
                              <node concept="1DoJHT" id="dI" role="2Oq$k0">
                                <property role="1Dpdpm" value="getContextNode" />
                                <uo k="s:originTrace" v="n:8849917859617055265" />
                                <node concept="3uibUv" id="dK" role="1Ez5kq">
                                  <ref role="3uigEE" to="wyt6:~Object" resolve="Object" />
                                </node>
                                <node concept="37vLTw" id="dL" role="1EMhIo">
                                  <ref role="3cqZAo" node="dt" resolve="_context" />
                                </node>
                              </node>
                              <node concept="2Rxl7S" id="dJ" role="2OqNvi">
                                <uo k="s:originTrace" v="n:8849917859617056929" />
                              </node>
                            </node>
                            <node concept="2Rf3mk" id="dH" role="2OqNvi">
                              <uo k="s:originTrace" v="n:8849917859617057585" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="2AHcQZ" id="dv" role="2AJF6D">
                      <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                      <uo k="s:originTrace" v="n:8849917859617053818" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="2AHcQZ" id="da" role="2AJF6D">
          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
          <uo k="s:originTrace" v="n:8849917859617053813" />
        </node>
      </node>
      <node concept="3uibUv" id="cQ" role="1zkMxy">
        <ref role="3uigEE" to="79pm:~BaseReferenceConstraintsDescriptor" resolve="BaseReferenceConstraintsDescriptor" />
        <uo k="s:originTrace" v="n:8849917859617053813" />
      </node>
    </node>
  </node>
</model>

