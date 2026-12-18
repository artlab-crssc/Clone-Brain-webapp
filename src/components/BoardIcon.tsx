import React from 'react';
import {
  Accessibility,
  Activity,
  AirVent,
  AlertOctagon,
  AlertTriangle,
  Armchair,
  Ban,
  Bed,
  BedDouble,
  BellRing,
  Brain,
  CheckCircle2,
  Clock,
  Coffee,
  Droplet,
  EyeOff,
  FastForward,
  Flame,
  Frown,
  Gauge,
  GlassWater,
  Hand,
  Handshake,
  Headphones,
  Heart,
  HeartHandshake,
  HelpCircle,
  Hospital,
  Hourglass,
  Meh,
  Mic,
  Moon,
  Pause,
  Pill,
  PlusCircle,
  RefreshCw,
  RotateCw,
  ShieldAlert,
  ShowerHead,
  Siren,
  Smile,
  Snowflake,
  Sparkles,
  Stethoscope,
  Sun,
  Thermometer,
  ThumbsDown,
  ThumbsUp,
  User,
  Users,
  Utensils,
  Volume2,
  Wind,
  X,
  XCircle,
  Zap,
} from 'lucide-react';

interface BoardIconProps {
  iconKey: string;
  size: number;
  color: string;
}

export const BoardIcon: React.FC<BoardIconProps> = ({ iconKey, size, color }) => {
  const props = { size, color, strokeWidth: 2.3 };

  switch (iconKey) {
    case 'thumb_up':
      return <ThumbsUp {...props} />;
    case 'thumb_down':
      return <ThumbsDown {...props} />;
    case 'pan_tool':
      return <Hand {...props} />;
    case 'block':
      return <Ban {...props} />;
    case 'front_hand':
      return <Hand {...props} />;
    case 'priority_high':
      return <AlertOctagon {...props} />;
    case 'add_circle':
      return <PlusCircle {...props} />;
    case 'check_circle':
      return <CheckCircle2 {...props} />;
    case 'warning':
      return <AlertTriangle {...props} />;
    case 'warning_amber':
      return <AlertTriangle {...props} />;
    case 'wc':
      return <Users {...props} />;
    case 'help_outline':
      return <HelpCircle {...props} />;
    case 'emergency':
      return <Siren {...props} />;
    case 'water_drop':
      return <Droplet {...props} />;
    case 'cleaning_services':
      return <Sparkles {...props} />;
    case 'bed':
      return <Bed {...props} />;
    case 'local_drink':
      return <GlassWater {...props} />;
    case 'restaurant':
      return <Utensils {...props} />;
    case 'wb_sunny':
      return <Sun {...props} />;
    case 'ac_unit':
      return <Snowflake {...props} />;
    case 'hotel':
      return <BedDouble {...props} />;
    case 'nights_stay':
      return <Moon {...props} />;
    case 'sit_up':
      return <Armchair {...props} />;
    case 'sync':
      return <RefreshCw {...props} />;
    case 'weekend':
      return <Coffee {...props} />;
    case 'sanitizer':
      return <Droplet {...props} />;
    case 'shower':
      return <ShowerHead {...props} />;
    case 'brightness_high':
      return <Sun {...props} />;
    case 'volume_up':
      return <Volume2 {...props} />;
    case 'psychology':
      return <Brain {...props} />;
    case 'accessibility':
      return <Accessibility {...props} />;
    case 'sick':
      return <Activity {...props} />;
    case 'dissatisfied':
      return <Meh {...props} />;
    case 'very_dissatisfied':
      return <Frown {...props} />;
    case 'rotate_right':
      return <RotateCw {...props} />;
    case 'air':
      return <Wind {...props} />;
    case 'flash_on':
      return <Zap {...props} />;
    case 'medication':
      return <Pill {...props} />;
    case 'medical_services':
      return <Stethoscope {...props} />;
    case 'thermostat':
      return <Thermometer {...props} />;
    case 'speed':
      return <Gauge {...props} />;
    case 'replay':
      return <RotateCw {...props} />;
    case 'hourglass_empty':
      return <Hourglass {...props} />;
    case 'fast_forward':
      return <FastForward {...props} />;
    case 'bedtime':
      return <Moon {...props} />;
    case 'visibility_off':
      return <EyeOff {...props} />;
    case 'support_agent':
      return <Headphones {...props} />;
    case 'family_restroom':
      return <Users {...props} />;
    case 'record_voice':
      return <Mic {...props} />;
    case 'pause':
      return <Pause {...props} />;
    case 'schedule':
      return <Clock {...props} />;
    case 'mood_bad':
      return <Frown {...props} />;
    case 'self_improvement':
      return <Smile {...props} />;
    case 'person':
      return <User {...props} />;
    case 'volunteer_activism':
      return <HeartHandshake {...props} />;
    case 'handshake':
      return <Handshake {...props} />;
    case 'waving_hand':
      return <Hand {...props} />;
    case 'close':
      return <X {...props} />;
    case 'cancel':
      return <XCircle {...props} />;
    case 'favorite':
      return <Heart {...props} />;
    case 'favorite_border':
      return <Heart {...props} />;
    case 'notification_important':
      return <BellRing {...props} />;
    case 'local_hospital':
      return <Hospital {...props} />;
    case 'coronavirus':
      return <ShieldAlert {...props} />;
    case 'local_fire':
      return <Flame {...props} />;
    case 'dangerous':
      return <AirVent {...props} />;
    default:
      return <Hand {...props} />;
  }
};
