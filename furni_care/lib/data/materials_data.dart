import 'package:flutter/material.dart';
import '../models/material_guide.dart';

const List<MaterialGuide> materialGuides = [
  MaterialGuide(
    id: 'wood',
    name: 'Wood',
    tagline: 'Warm, classic and long-lasting',
    description:
        'Solid and veneered wood furniture brings warmth to a room, but it '
        'reacts to moisture, heat and sunlight. Gentle, regular care keeps '
        'the grain rich and the finish intact.',
    image: 'assets/images/wood.jpg',
    icon: Icons.park_outlined,
    cleaning: [
      'Dust weekly with a soft, dry microfiber cloth, following the grain.',
      'For grime, wipe with a cloth barely damp with water and a drop of mild dish soap.',
      'Dry immediately with a clean, soft towel.',
      'Wipe spills right away to prevent stains and rings.',
    ],
    maintenance: [
      'Apply furniture wax or oil 2 to 4 times a year, depending on the finish.',
      'Use coasters, placemats and trivets on tabletops.',
      'Keep wood away from radiators, vents and direct sunlight.',
      'Keep indoor humidity steady, ideally between 40% and 55%.',
      'Rotate decor items now and then so the finish ages evenly.',
    ],
    avoid: [
      'Soaking the wood or using a wet cloth.',
      'Silicone-based sprays and harsh household cleaners.',
      'Placing hot dishes directly on the surface.',
      'Abrasive pads that scratch the finish.',
    ],
  ),
  MaterialGuide(
    id: 'leather',
    name: 'Leather',
    tagline: 'Rich, supple and made to age well',
    description:
        'Leather is durable and develops character over time, but it dries '
        'out and cracks without moisture. A little regular attention keeps '
        'it soft and resistant to stains.',
    image: 'assets/images/leather.jpg',
    icon: Icons.chair_alt_outlined,
    cleaning: [
      'Vacuum seams and crevices gently with a soft brush attachment.',
      'Wipe with a soft cloth lightly dampened with distilled water.',
      'For stubborn marks, use a pH-balanced leather cleaner.',
      'Blot spills immediately; never rub.',
    ],
    maintenance: [
      'Apply a quality leather conditioner every 6 to 12 months.',
      'Test any product on a hidden area first.',
      'Keep at least 30 cm away from heaters and fireplaces.',
      'Keep out of direct sunlight to prevent fading and drying.',
      'Plump and rotate cushions to even out wear.',
    ],
    avoid: [
      'Alcohol, bleach, ammonia or solvent-based cleaners.',
      'Saturating the leather with water.',
      'Baby wipes and multipurpose sprays.',
      'Sharp objects, pet claws and rivets that can scratch.',
    ],
  ),
  MaterialGuide(
    id: 'fabric',
    name: 'Fabric',
    tagline: 'Soft, cozy and full of variety',
    description:
        'Upholstery fabrics trap dust and absorb spills quickly. Check the '
        'care label first: codes such as W, S, WS and X tell you which '
        'cleaning method is safe.',
    image: 'assets/images/fabric.jpg',
    icon: Icons.weekend_outlined,
    cleaning: [
      'Vacuum weekly with an upholstery attachment.',
      'Blot spills with a clean white cloth, working from the edge inward.',
      'Spot-clean with mild soap and water (code W or WS), or a dry-cleaning solvent (code S).',
      'Let the fabric air dry fully and brush the nap back into place.',
    ],
    maintenance: [
      'Flip and rotate removable cushions every month.',
      'Fluff cushions regularly to keep their shape.',
      'Use a fabric protector spray after a deep clean.',
      'Hire a professional cleaner once a year for large pieces.',
      'Keep out of strong sun to prevent fading.',
    ],
    avoid: [
      'Rubbing stains, which pushes them deeper.',
      'Using water on fabrics marked with code S or X.',
      'Hot hair dryers to speed up drying.',
      'Bleach or strong colour-lifting cleaners.',
    ],
  ),
  MaterialGuide(
    id: 'glass',
    name: 'Glass',
    tagline: 'Light, modern and elegant',
    description:
        'Glass tabletops and shelves make a room feel open and bright. They '
        'show every fingerprint, and a few simple habits keep them clear '
        'and scratch-free.',
    image: 'assets/images/glass.jpg',
    icon: Icons.table_restaurant_outlined,
    cleaning: [
      'Wipe dust off with a dry microfiber cloth first.',
      'Spray glass cleaner, or a 1:1 mix of water and white vinegar, onto the cloth, not the glass.',
      'Wipe in an S-pattern, then buff dry with a lint-free cloth.',
      'Use a soft cloth with mild soap for sticky marks.',
    ],
    maintenance: [
      'Use felt pads or coasters under decor and drinks.',
      'Check edges and corners regularly for chips or cracks.',
      'Wipe up spills quickly so they do not leave residue or marks.',
      'Lift heavy items rather than sliding them across the surface.',
    ],
    avoid: [
      'Abrasive sponges, steel wool and gritty powders.',
      'Cleaning sprays that run into frames and joints.',
      'Placing very hot pans directly on the glass.',
      'Dragging heavy or rough objects across it.',
    ],
  ),
  MaterialGuide(
    id: 'metal',
    name: 'Metal',
    tagline: 'Sturdy, sleek and industrial',
    description:
        'Metal frames and fittings are tough, but they can rust, tarnish or '
        'scratch. Keeping them dry and clean is the key, especially for '
        'outdoor pieces.',
    image: 'assets/images/metal.jpg',
    icon: Icons.construction_outlined,
    cleaning: [
      'Dust with a dry microfiber cloth.',
      'Wash with warm water and a few drops of mild dish soap.',
      'Rinse with a clean damp cloth and dry right away.',
      'For light rust, rub gently with a baking soda paste and rinse.',
    ],
    maintenance: [
      'Touch up chips and scratches with matching paint to stop rust.',
      'Apply a thin coat of furniture wax or clear sealant to protect the finish.',
      'Tighten screws and joints a few times a year.',
      'Cover or store outdoor metal furniture during rain and winter.',
    ],
    avoid: [
      'Steel wool and rough scouring pads.',
      'Leaving water standing on the surface.',
      'Bleach and acidic cleaners on painted or brushed metal.',
      'Dragging pieces across floors; lift them instead.',
    ],
  ),
];
