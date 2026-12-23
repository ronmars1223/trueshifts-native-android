import React, {createContext, useContext, useLayoutEffect, useRef, useState} from 'react';
import {Animated, Pressable, StyleSheet, Text, View, ScrollView} from 'react-native';
import {Sheet, Transition, usePressScale, useReducedMotion, useTint} from './Motion';
import {Icon} from './Icon';

export const Theme = createContext(null);
export const useTheme = () => useContext(Theme);

const AnimatedPressable = Animated.createAnimatedComponent(Pressable);
const font = {fontFamily:'Inter'};

export function theme(dark) {
  const ink = dark ? '#F3F7FF' : '#0B1220';
  const muted = dark ? '#B5C5DE' : '#5B6783';
  const line = dark ? '#33466B' : '#E9EDF5';
  const paper = dark ? '#13233C' : '#FFFFFF';
  const blue = '#3D63DD';
  const link = dark ? '#ABC4FF' : blue;
  const tint = dark ? '#21375D' : '#E9EFFF';
  const selected = dark ? '#314C80' : '#DCE6FF';
  const deepBlue = dark ? '#E1EBFF' : '#2B4BB5';
  return StyleSheet.create({
    page:{flex:1,backgroundColor:dark ? '#081325' : '#F7F8FC'},
    flex:{flex:1},
    row:{flexDirection:'row',alignItems:'center',gap:8},
    wrap:{flexDirection:'row',alignItems:'center',flexWrap:'wrap',gap:8},
    between:{flexDirection:'row',alignItems:'center',justifyContent:'space-between',gap:8},
    toolbar:{minHeight:76,paddingHorizontal:20,paddingVertical:12,flexDirection:'row',alignItems:'center',gap:10},
    inset:{paddingHorizontal:20,paddingTop:2,paddingBottom:28,gap:12},
    card:{backgroundColor:paper,borderWidth:1,borderColor:line,padding:17,borderRadius:24,gap:10},
    hero:{backgroundColor:tint,borderRadius:24,padding:20,gap:8},
    big:{...font,fontSize:28,fontWeight:'800',color:ink,letterSpacing:-0.9},
    figure:{...font,fontSize:32,fontWeight:'700',letterSpacing:-1,color:ink,fontVariant:['tabular-nums']},
    title:{...font,fontSize:19,fontWeight:'700',color:ink,letterSpacing:-0.4},
    bold:{...font,fontSize:16,fontWeight:'700',color:ink,letterSpacing:-0.25},
    body:{...font,fontSize:15,lineHeight:21,color:ink},
    note:{...font,fontSize:14,lineHeight:20,color:muted},
    dim:{...font,fontSize:13,fontWeight:'500',color:muted},
    label:{...font,fontSize:14,fontWeight:'600',color:link},
    light:{color:'#FFFFFF'}, summary:{...font,color:muted,fontSize:14},
    line:{height:1,backgroundColor:line,marginVertical:4},
    touch:{minHeight:44,minWidth:44,alignItems:'center',justifyContent:'center',paddingHorizontal:4,borderRadius:24},
    primary:{borderRadius:32,minHeight:50,paddingHorizontal:16,paddingVertical:11,backgroundColor:blue},
    disabled:{backgroundColor:line},
    soft:{borderRadius:28,minHeight:48,paddingHorizontal:16,paddingVertical:10,backgroundColor:tint},
    chip:{borderWidth:1,borderColor:line,borderRadius:30,backgroundColor:paper,paddingHorizontal:14,paddingVertical:8},
    selected:{backgroundColor:selected,borderColor:selected},
    chipLabel:{...font,fontWeight:'600',fontSize:14,color:ink,textAlign:'center'},
    selectedLabel:{color:deepBlue},
    circle:{width:44,height:44,borderRadius:22,borderWidth:1,borderColor:line,backgroundColor:paper},
    inputError:{color:dark ? '#FFB8B8' : '#B42318'},
    field:{...font,color:ink,fontSize:16,minHeight:116,borderRadius:16,borderWidth:1,
      borderColor:dark ? '#52698B' : '#D3DCEC',padding:14,textAlignVertical:'top',backgroundColor:paper},
    menu:{backgroundColor:paper,paddingHorizontal:24,paddingBottom:20,paddingTop:12,
      borderTopLeftRadius:28,borderTopRightRadius:28,maxHeight:'85%'},
    profileIcon:{minWidth:44,minHeight:44,borderRadius:24,backgroundColor:blue,alignItems:'center',justifyContent:'center'},
    nav:{flexDirection:'row',minHeight:64,alignItems:'center',backgroundColor:paper,borderTopWidth:1,borderColor:line,paddingVertical:4},
    inactiveIcon:{color:dark ? muted : '#6B7794'},
    active:{...font,color:link},
    pressed:{backgroundColor:dark ? '#314C80' : '#DCE6FF'},
    pressedChip:{backgroundColor:dark ? '#3A5689' : '#CAD9FF'},
    pressedPrimary:{backgroundColor:'#2B4BB5'},
    info:{backgroundColor:dark ? '#233B67' : '#EDF1FC',color:deepBlue},
    star:{color:dark ? '#FFCD69' : '#906109'},
  });
}

export function Button({title,onPress,type,disabled,children,style,card,...props}) {
  const s = useTheme();
  const [pressed,setPressed] = useState(false);
  const base = [s.touch,s[type],style,disabled && type === 'primary' && s.disabled];
  const fill = StyleSheet.flatten(base).backgroundColor || 'transparent';
  const strong = fill === s.primary.backgroundColor;
  const selectedChip = type === 'chip' && fill === s.selected.backgroundColor;
  const highlight = strong ? s.pressedPrimary : selectedChip ? s.pressedChip : s.pressed;
  const color = pressed && !disabled ? highlight.backgroundColor : fill;
  const scale = usePressScale(pressed && !disabled);
  const backgroundColor = useTint(color);
  const label = disabled ? s.dim.color : type === 'primary' ? s.light.color :
    type === 'soft' || pressed ? s.selectedLabel.color : s.label.color;
  const button = <AnimatedPressable accessibilityRole="button" accessibilityLabel={title} disabled={disabled}
    accessibilityState={{disabled:!!disabled}} onPress={onPress} {...props}
    onPressIn={() => setPressed(true)} onPressOut={() => setPressed(false)}
    style={[base,{backgroundColor},scale]}>
    {children || <TintedText style={[s.label,{textAlign:'center'}]} color={label}>{title}</TintedText>}
  </AnimatedPressable>;
  return card ? <Transition>{button}</Transition> : button;
}

export function TintedText({color,style,children}) {
  const tint = useTint(color);
  return <Animated.Text style={[style,{color:tint}]}>{children}</Animated.Text>;
}

export function Header({title,back,backLabel='Back',disabled,children}) {
  const s = useTheme();
  return <View style={s.toolbar}>
    <Button type="circle" title={backLabel} onPress={back} disabled={disabled || !back}>
      <Icon name="Back" color={s.chipLabel.color} size={20}/>
    </Button>
    <Text accessibilityRole="header" style={[s.title,s.flex,{fontSize:22}]}>{title}</Text>
    {children}
  </View>;
}

export function Badge({text,warm,info,accessibilityLabel}) {
  const s = useTheme();
  const tone = info ? s.info : warm ? {backgroundColor:'#FFF3D6',color:'#7A5A12'} :
    {backgroundColor:'#E3F4EB',color:'#1F6B4A'};
  return <Text accessibilityLabel={accessibilityLabel} style={[font,tone,{fontSize:12,fontWeight:'600',
    borderRadius:20,paddingVertical:5,paddingHorizontal:11}]}>{text}</Text>;
}

// Keep a selected chip visible even when the choice came from a sheet or the text size changed.
export function ChoiceStrip({children,style,contentContainerStyle}) {
  const ref = useRef(null);
  const viewport = useRef(0);
  const layouts = useRef(new Map());
  const reduced = useReducedMotion();
  const choices = React.Children.toArray(children);
  const selected = choices.find(item => item.props.selected || item.props.accessibilityState?.selected)?.key;
  const previous = useRef(selected);
  function reveal(animated) {
    const layout = layouts.current.get(selected);
    if (!layout || !viewport.current) return;
    ref.current?.scrollTo({x:Math.max(0,layout.x + (layout.width - viewport.current)/2),animated});
  }
  useLayoutEffect(() => {
    reveal(previous.current !== selected && !reduced);
    previous.current = selected;
  },[selected,reduced]);
  return <ScrollView horizontal ref={ref} showsHorizontalScrollIndicator={false} style={style}
    contentContainerStyle={contentContainerStyle} onLayout={event => {
      viewport.current = event.nativeEvent.layout.width;
      reveal(false);
    }}>
    {choices.map(item => React.cloneElement(item,{onLayout:event => {
      layouts.current.set(item.key,event.nativeEvent.layout);
      if (item.key === selected) reveal(false);
    }}))}
  </ScrollView>;
}

export function Chip({title,label=title,selected,count,style,...props}) {
  const s = useTheme();
  const borderColor = useTint(selected ? s.selected.borderColor : s.chip.borderColor);
  return <Button title={title} type="chip" accessibilityState={{selected:!!selected,disabled:!!props.disabled}}
    accessibilityHint={count ? String(count) : undefined} style={[s.row,selected && s.selected,{borderColor},style]} {...props}>
    <TintedText style={s.chipLabel} color={selected ? s.selectedLabel.color : s.chipLabel.color}>{label}</TintedText>
    {!!count && <Text style={[s.label,s.info,{fontSize:12,borderRadius:12,paddingHorizontal:7}]}>{count}</Text>}
  </Button>;
}

export function Menu({title,choices,close,choose,value}) {
  const s = useTheme();
  const [pending,select] = useState(value);
  const filter = value != null;
  return <Sheet close={close} style={s.menu}>{dismiss => {
    const apply = name => dismiss(() => {close(); choose(name);});
    return <>
      <View style={s.between}>
        <Text accessibilityRole="header" style={s.title}>{title}</Text>
        {!filter && <Button title="Cancel" onPress={() => dismiss()}/>}
      </View>
      <ScrollView style={{marginVertical:10}} keyboardShouldPersistTaps="handled">
        {choices.map(name => {
          const checked = pending === name;
          return <Button key={name} title={name} style={[s.between,{minHeight:53,paddingHorizontal:0}]}
            accessibilityRole={filter ? 'radio' : 'button'} accessibilityState={filter ? {checked} : {}}
            onPress={() => filter ? select(name) : apply(name)}>
            <Text style={[s.body,s.flex,{fontSize:16,fontWeight:checked ? '800' : '500'}]}>{name}</Text>
            {filter && <View style={{borderRadius:12,width:24,height:24,padding:4,borderWidth:2,borderColor:checked ? s.active.color : '#97a7c6'}}>
              {checked && <View style={{flex:1,borderRadius:10,backgroundColor:s.active.color}}/>}
            </View>}
          </Button>;
        })}
      </ScrollView>
      {filter && <Button title="Apply filter" type="primary" onPress={() => apply(pending)}/>}
    </>;
  }}</Sheet>;
}
