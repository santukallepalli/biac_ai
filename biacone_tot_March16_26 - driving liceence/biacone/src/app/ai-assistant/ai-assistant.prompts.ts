export type QuickStartIcon = 'vendors' | 'routes' | 'visitors' | 'gates' | 'fleet' | 'units';
export type AiModuleName = 'Admin' | 'Visitor' | 'Vehicle' | 'Vendor' | 'Pass';

export interface QuickStartPrompt {
  id: string;
  category: string;
  module?: AiModuleName;
  icon: QuickStartIcon;
  title: string;
  description: string;
  prompt: string;
}

export type AiQuickStartPrompt = QuickStartPrompt;

export const BIAC_PROMPT_POOL: QuickStartPrompt[] = [
  // VENDORS (4)
  {
    id: 'vendors-active',
    category: 'VENDORS',
    module: 'Vendor',
    icon: 'vendors',
    title: 'Active Vendors',
    description: 'List approved vendor & contractor agencies',
    prompt: 'Show all active approved vendors'
  },
  {
    id: 'vendors-by-unit',
    category: 'VENDORS',
    module: 'Vendor',
    icon: 'vendors',
    title: 'Vendors by Unit',
    description: 'Count approved contractors per unit',
    prompt: 'Show approved vendor count grouped by operational unit'
  },
  {
    id: 'vendors-licences',
    category: 'VENDORS',
    module: 'Vendor',
    icon: 'vendors',
    title: 'Licence Compliance',
    description: 'Vendors with expired or expiring licences',
    prompt: 'Show approved vendors with expired or expiring contract licences'
  },
  {
    id: 'vendors-transport',
    category: 'VENDORS',
    module: 'Vendor',
    icon: 'vendors',
    title: 'Transport Agencies',
    description: 'View approved bus & transport operators',
    prompt: 'Show approved bus and transport vendor agencies'
  },

  // BUS SHIFTS (4)
  {
    id: 'bus-unit3-jan25',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    icon: 'routes',
    title: 'Unit 3 Morning Shift',
    description: 'Jan 2025 morning bus entries for Unit 3',
    prompt: 'Brandix Apparel India Unit-3 how many busses entered into morning shift on january 2025'
  },
  {
    id: 'bus-shift-compare',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    icon: 'routes',
    title: 'Shift Comparison',
    description: 'Compare Jan 2025 morning buses by unit',
    prompt: 'Compare morning shift bus entries across all units in January 2025'
  },
  {
    id: 'bus-unit1-jan25',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    icon: 'routes',
    title: 'Unit 1 Bus Volume',
    description: 'Jan 2025 morning bus entries for Unit 1',
    prompt: 'How many buses entered Brandix Apparel India Unit-1 in morning shift in January 2025?'
  },
  {
    id: 'bus-active-routes',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    icon: 'routes',
    title: 'Active Bus Routes',
    description: 'Count active bus routes per facility unit',
    prompt: 'How many active bus routes are configured for each unit?'
  },

  // VISITORS (4)
  {
    id: 'visitors-by-unit',
    category: 'VISITORS',
    module: 'Visitor',
    icon: 'visitors',
    title: 'Visitor Gate Activity',
    description: 'Recent visitor check-ins grouped by unit',
    prompt: 'Show recent visitor gate entries grouped by unit'
  },
  {
    id: 'visitors-top-units',
    category: 'VISITORS',
    module: 'Visitor',
    icon: 'visitors',
    title: 'Top Visitor Units',
    description: 'Units with the highest visitor volume',
    prompt: 'Which operational units have the highest visitor counts?'
  },
  {
    id: 'visitors-status-split',
    category: 'VISITORS',
    module: 'Visitor',
    icon: 'visitors',
    title: 'Visitor Status Split',
    description: 'Breakdown of visitor approval statuses',
    prompt: 'Show visitor counts grouped by status across BIACONE'
  },
  {
    id: 'visitors-recent',
    category: 'VISITORS',
    module: 'Visitor',
    icon: 'visitors',
    title: 'Recent Visitors',
    description: 'See the latest visitors logged at gates',
    prompt: 'Show the most recent visitor gate transactions'
  },

  // GATE PASSES (4)
  {
    id: 'passes-recent-vehicles',
    category: 'GATE PASSES',
    module: 'Pass',
    icon: 'gates',
    title: 'Recent Gate Entries',
    description: 'Latest vehicles entering the facility',
    prompt: 'Which vehicles entered recently?'
  },
  {
    id: 'passes-by-unit',
    category: 'GATE PASSES',
    module: 'Pass',
    icon: 'gates',
    title: 'Pass Activity by Unit',
    description: 'Recent gate pass transactions per unit',
    prompt: 'Show recent pass transaction counts grouped by unit'
  },
  {
    id: 'passes-by-type',
    category: 'GATE PASSES',
    module: 'Pass',
    icon: 'gates',
    title: 'Pass Type Summary',
    description: 'Count active passes by category',
    prompt: 'Show gate pass counts grouped by pass type'
  },
  {
    id: 'passes-vehicle-volume',
    category: 'GATE PASSES',
    module: 'Pass',
    icon: 'gates',
    title: 'Vehicle Gate Volume',
    description: 'Busiest units for recent gate movements',
    prompt: 'Which units have the highest vehicle gate transaction counts?'
  },

  // FLEET (4)
  {
    id: 'fleet-compliance',
    category: 'FLEET',
    module: 'Vehicle',
    icon: 'fleet',
    title: 'Fleet Compliance',
    description: 'Vehicles with expired insurance or fitness',
    prompt: 'Show registered fleet vehicles with expired insurance or fitness'
  },
  {
    id: 'fleet-by-unit',
    category: 'FLEET',
    module: 'Vehicle',
    icon: 'fleet',
    title: 'Fleet by Unit',
    description: 'Count registered vehicles across units',
    prompt: 'Show registered vehicle count grouped by unit'
  },
  {
    id: 'fleet-permit-puc',
    category: 'FLEET',
    module: 'Vehicle',
    icon: 'fleet',
    title: 'Permit & PUC Status',
    description: 'Fleet vehicles with expired permit or PUC',
    prompt: 'Show fleet vehicles with expired pollution certificate or permit'
  },
  {
    id: 'fleet-categories',
    category: 'FLEET',
    module: 'Vehicle',
    icon: 'fleet',
    title: 'Vehicle Categories',
    description: 'Registered fleet breakdown by vehicle type',
    prompt: 'Show registered vehicle counts grouped by vehicle type'
  },

  // UNITS (4)
  {
    id: 'units-active',
    category: 'UNITS',
    module: 'Admin',
    icon: 'units',
    title: 'Operational Units',
    description: 'List all active BIACONE facility units',
    prompt: 'List all active operational units in BIACONE'
  },
  {
    id: 'units-overview',
    category: 'UNITS',
    module: 'Vehicle',
    icon: 'units',
    title: 'Unit Overview',
    description: 'Compare active routes and fleet per unit',
    prompt: 'Show active bus route count and registered fleet count per unit'
  },
  {
    id: 'units-departments',
    category: 'UNITS',
    module: 'Admin',
    icon: 'units',
    title: 'Department Roster',
    description: 'List active departments across BIACONE',
    prompt: 'List all active departments configured in BIACONE'
  },
  {
    id: 'units-cancelled-routes',
    category: 'UNITS',
    module: 'Vehicle',
    icon: 'units',
    title: 'Cancelled Bus Routes',
    description: 'Recent revised or cancelled shift routes',
    prompt: 'Show recent revised or cancelled bus route counts by unit'
  }
];
