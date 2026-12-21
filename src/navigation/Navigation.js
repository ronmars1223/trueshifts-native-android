import React from 'react';
import {View} from 'react-native';
import {Button,TintedText,useTheme} from '../components/ui';
import {Icon} from '../components/Icon';

const tabs = ['Shifts','Hours','Inbox','Profile','More'];

export function Navigation({route,visit,openMore,highlight,active,disabled}) {
  const s = useTheme();
  const current = tabs.includes(route) ? route : 'More';
  return <View style={s.nav} importantForAccessibility={active ? 'no-hide-descendants' : 'auto'}
    pointerEvents={active ? 'none' : 'auto'}>
    {tabs.map(name => {
      const selected = current === name;
      const color = selected ? s.active.color : s.dim.color;
      const button = <Button title={name} accessibilityRole="tab" disabled={disabled} accessibilityState={{selected,disabled}}
        onPress={name === 'More' ? openMore : () => visit(name)} style={{paddingVertical:5,gap:3}}>
        <Icon name={name} color={selected ? color : s.inactiveIcon.color}/>
        <TintedText style={[s.label,{fontSize:12,textAlign:'center'}]} color={color}>{name}</TintedText>
      </Button>;
      return <View key={name} style={s.flex}>{name === 'More' ? highlight(button) : button}</View>;
    })}
  </View>;
}
