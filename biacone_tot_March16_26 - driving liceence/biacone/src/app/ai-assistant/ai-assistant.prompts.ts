export type QuickStartIcon = 'vendors' | 'routes' | 'visitors' | 'gates' | 'fleet' | 'units';
export type AiModuleName = 'Admin' | 'Visitor' | 'Vehicle' | 'Vendor' | 'Pass';
export type PromptScope = 'all' | 'unit' | 'any';

export interface QuickStartPrompt {
  id: string;
  category: string;
  module?: AiModuleName;
  scope: PromptScope;
  icon: QuickStartIcon;
  title: string;
  description: string;
  prompt: string;
}

export type AiQuickStartPrompt = QuickStartPrompt;

export const BIAC_PROMPT_POOL: QuickStartPrompt[] = [
  // =========================================================================
  // GLOBAL / SUPER ADMIN PROMPTS (scope: 'all')
  // =========================================================================

  // VENDORS (Global)
  {
    id: 'vendors-active',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'all',
    icon: 'vendors',
    title: 'Active Vendors',
    description: 'List approved vendor & contractor agencies',
    prompt: 'Show all active approved vendors'
  },
  {
    id: 'vendors-by-unit',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'all',
    icon: 'vendors',
    title: 'Vendors by Unit',
    description: 'Count approved contractors per unit',
    prompt: 'Show approved vendor count grouped by operational unit'
  },
  {
    id: 'vendors-licences',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'all',
    icon: 'vendors',
    title: 'Licence Compliance',
    description: 'Vendors with expired or expiring licences',
    prompt: 'Show approved vendors with expired or expiring contract licences'
  },
  {
    id: 'vendors-transport',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'all',
    icon: 'vendors',
    title: 'Transport Agencies',
    description: 'View approved bus & transport operators',
    prompt: 'Show approved bus and transport vendor agencies'
  },

  // BUS SHIFTS (Global)
  {
    id: 'bus-unit3-jan25',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'routes',
    title: 'Unit 3 Morning Shift',
    description: 'Jan 2025 morning bus entries for Unit 3',
    prompt: 'Brandix Apparel India Unit-3 how many busses entered into morning shift on january 2025'
  },
  {
    id: 'bus-shift-compare',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'routes',
    title: 'Shift Comparison',
    description: 'Compare Jan 2025 morning buses by unit',
    prompt: 'Compare morning shift bus entries across all units in January 2025'
  },
  {
    id: 'bus-unit1-jan25',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'routes',
    title: 'Unit 1 Bus Volume',
    description: 'Jan 2025 morning bus entries for Unit 1',
    prompt: 'How many buses entered Brandix Apparel India Unit-1 in morning shift in January 2025?'
  },
  {
    id: 'bus-active-routes',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'routes',
    title: 'Active Bus Routes',
    description: 'Count active bus routes per facility unit',
    prompt: 'How many active bus routes are configured for each unit?'
  },

  // VISITORS (Global)
  {
    id: 'visitors-by-unit',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'all',
    icon: 'visitors',
    title: 'Visitor Gate Activity',
    description: 'Recent visitor check-ins grouped by unit',
    prompt: 'Show recent visitor gate entries grouped by unit'
  },
  {
    id: 'visitors-top-units',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'all',
    icon: 'visitors',
    title: 'Top Visitor Units',
    description: 'Units with the highest visitor volume',
    prompt: 'Which operational units have the highest visitor counts?'
  },
  {
    id: 'visitors-status-split',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'all',
    icon: 'visitors',
    title: 'Visitor Status Split',
    description: 'Breakdown of visitor approval statuses',
    prompt: 'Show visitor counts grouped by status across BIACONE'
  },
  {
    id: 'visitors-recent',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'all',
    icon: 'visitors',
    title: 'Recent Visitors',
    description: 'See the latest visitors logged at gates',
    prompt: 'Show the most recent visitor gate transactions'
  },

  // GATE PASSES (Global)
  {
    id: 'passes-recent-vehicles',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'all',
    icon: 'gates',
    title: 'Recent Gate Entries',
    description: 'Latest vehicles entering the facility',
    prompt: 'Which vehicles entered recently?'
  },
  {
    id: 'passes-by-unit',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'all',
    icon: 'gates',
    title: 'Pass Activity by Unit',
    description: 'Recent gate pass transactions per unit',
    prompt: 'Show recent pass transaction counts grouped by unit'
  },
  {
    id: 'passes-by-type',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'all',
    icon: 'gates',
    title: 'Pass Type Summary',
    description: 'Count active passes by category',
    prompt: 'Show gate pass counts grouped by pass type'
  },
  {
    id: 'passes-vehicle-volume',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'all',
    icon: 'gates',
    title: 'Vehicle Gate Volume',
    description: 'Busiest units for recent gate movements',
    prompt: 'Which units have the highest vehicle gate transaction counts?'
  },

  // FLEET (Global)
  {
    id: 'fleet-compliance',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'all',
    icon: 'fleet',
    title: 'Fleet Compliance',
    description: 'Vehicles with expired insurance or fitness',
    prompt: 'Show registered fleet vehicles with expired insurance or fitness'
  },
  {
    id: 'fleet-by-unit',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'all',
    icon: 'fleet',
    title: 'Fleet by Unit',
    description: 'Count registered vehicles across units',
    prompt: 'Show registered vehicle count grouped by unit'
  },
  {
    id: 'fleet-permit-puc',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'all',
    icon: 'fleet',
    title: 'Permit & PUC Status',
    description: 'Fleet vehicles with expired permit or PUC',
    prompt: 'Show fleet vehicles with expired pollution certificate or permit'
  },
  {
    id: 'fleet-categories',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'all',
    icon: 'fleet',
    title: 'Vehicle Categories',
    description: 'Registered fleet breakdown by vehicle type',
    prompt: 'Show registered vehicle counts grouped by vehicle type'
  },

  // UNITS (Global)
  {
    id: 'units-active',
    category: 'UNITS',
    module: 'Admin',
    scope: 'all',
    icon: 'units',
    title: 'Operational Units',
    description: 'List all active BIACONE facility units',
    prompt: 'List all active operational units in BIACONE'
  },
  {
    id: 'units-overview',
    category: 'UNITS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'units',
    title: 'Unit Overview',
    description: 'Compare active routes and fleet per unit',
    prompt: 'Show active bus route count and registered fleet count per unit'
  },
  {
    id: 'units-departments',
    category: 'UNITS',
    module: 'Admin',
    scope: 'all',
    icon: 'units',
    title: 'Department Roster',
    description: 'List active departments across BIACONE',
    prompt: 'List all active departments configured in BIACONE'
  },
  {
    id: 'units-cancelled-routes',
    category: 'UNITS',
    module: 'Vehicle',
    scope: 'all',
    icon: 'units',
    title: 'Cancelled Bus Routes',
    description: 'Recent revised or cancelled shift routes',
    prompt: 'Show recent revised or cancelled bus route counts by unit'
  },

  // =========================================================================
  // UNIT-SCOPED PROMPTS (scope: 'unit' — safe for non-Super-Admin roles)
  // =========================================================================

  // VENDORS (Unit-Safe — 6 prompts)
  {
    id: 'vendors-unit-active',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Approved Vendors',
    description: 'List active approved contractors in my unit',
    prompt: 'Show all active approved vendor agencies in my unit'
  },
  {
    id: 'vendors-unit-licences',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Licence Compliance',
    description: 'Vendors with expired or expiring licences',
    prompt: 'Show approved vendors in my unit with expired or expiring contract licences'
  },
  {
    id: 'vendors-unit-transport',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Transport Agencies',
    description: 'Approved bus & transport operators in my unit',
    prompt: 'Show approved bus and transport vendor agencies in my unit'
  },
  {
    id: 'vendors-unit-clearances',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Clearance Pipeline',
    description: 'Security, Safety & Admin-HOD approval split',
    prompt: 'Show vendor clearance status across security, safety, and admin-HOD stages in my unit'
  },
  {
    id: 'vendors-unit-workforce',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Contractor Headcount',
    description: 'Active workers, supervisors & drivers',
    prompt: 'Show active contractor worker, supervisor, and driver counts for vendors in my unit'
  },
  {
    id: 'vendors-unit-drivers',
    category: 'VENDORS',
    module: 'Vendor',
    scope: 'unit',
    icon: 'vendors',
    title: 'Driver Licences',
    description: 'Drivers with expired or expiring licences',
    prompt: 'Show contractor drivers in my unit with expired or expiring driving licences'
  },

  // VEHICLE: BUS SHIFTS & FLEET (Unit-Safe — 7 prompts)
  {
    id: 'bus-unit-morning-jan25',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'routes',
    title: 'Morning Shift Buses',
    description: 'Jan 2025 morning bus entries in my unit',
    prompt: 'How many buses entered my unit during the morning shift in January 2025?'
  },
  {
    id: 'bus-unit-active-routes',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'routes',
    title: 'Active Bus Routes',
    description: 'Configured active bus routes for my unit',
    prompt: 'Show all active bus routes configured for my unit'
  },
  {
    id: 'bus-unit-cancelled-routes',
    category: 'BUS SHIFTS',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'routes',
    title: 'Revised Bus Routes',
    description: 'Recent cancelled or revised shift routes',
    prompt: 'Show recent revised or cancelled bus routes for my unit'
  },
  {
    id: 'fleet-unit-compliance',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'fleet',
    title: 'Fleet Compliance',
    description: 'Vehicles with expired insurance or fitness',
    prompt: 'Show registered fleet vehicles in my unit with expired insurance or fitness'
  },
  {
    id: 'fleet-unit-permit-puc',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'fleet',
    title: 'Permit & PUC Status',
    description: 'Vehicles with expired permit or PUC',
    prompt: 'Show fleet vehicles in my unit with expired pollution certificate or permit'
  },
  {
    id: 'fleet-unit-categories',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'fleet',
    title: 'Vehicle Categories',
    description: 'Registered fleet breakdown by vehicle type',
    prompt: 'Show registered vehicle counts grouped by vehicle type in my unit'
  },
  {
    id: 'fleet-unit-rag',
    category: 'FLEET',
    module: 'Vehicle',
    scope: 'unit',
    icon: 'fleet',
    title: 'RAG Inspection Scores',
    description: 'Red, Amber & Green fleet inspection summary',
    prompt: 'Show the RAG vehicle inspection status breakdown in my unit'
  },

  // VISITORS (Unit-Safe — 6 prompts)
  {
    id: 'visitors-unit-recent',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Recent Visitors',
    description: 'Latest visitor entries logged for my unit',
    prompt: 'Show the most recent visitor entries for my unit'
  },
  {
    id: 'visitors-unit-status',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Visitor Status Split',
    description: 'Breakdown of visitor statuses in my unit',
    prompt: 'Show visitor counts grouped by status in my unit'
  },
  {
    id: 'visitors-unit-inside',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Active Check-Ins',
    description: 'Visitors currently checked IN at my unit',
    prompt: 'Show visitors currently marked IN for my unit'
  },
  {
    id: 'visitors-unit-vehicles',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Visitor Vehicles',
    description: 'Dedicated visitor vehicle gate passes',
    prompt: 'Show recent visitor vehicle gate passes in my unit'
  },
  {
    id: 'visitors-unit-approvals',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Approval Summary',
    description: 'Approved vs rejected visitor requests',
    prompt: 'Show visitor counts grouped by approval status in my unit'
  },
  {
    id: 'visitors-unit-categories',
    category: 'VISITORS',
    module: 'Visitor',
    scope: 'unit',
    icon: 'visitors',
    title: 'Visitor Categories',
    description: 'Official, foreigner, interview & temp passes',
    prompt: 'Show visitor counts grouped by visitor category in my unit'
  },

  // GATE PASSES (Unit-Safe — 6 prompts)
  {
    id: 'passes-unit-recent-vehicles',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Recent Vehicle Entries',
    description: 'Latest pass vehicles entering my unit',
    prompt: 'Which pass vehicles entered my unit recently?'
  },
  {
    id: 'passes-unit-by-type',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Pass Type Summary',
    description: 'Active gate passes by worker, supervisor & driver',
    prompt: 'Show active gate pass counts grouped by pass type in my unit'
  },
  {
    id: 'passes-unit-pending',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Pending Submissions',
    description: 'Gate passes awaiting security or unit approval',
    prompt: 'Show gate passes grouped by submission status in my unit'
  },
  {
    id: 'passes-unit-expiring',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Expiring Gate Passes',
    description: 'Passes expiring soon in my unit',
    prompt: 'Show gate passes expiring within the next 30 days in my unit'
  },
  {
    id: 'passes-unit-swipes',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Unit Gate Swipes',
    description: 'Recent pass movements recorded at my unit',
    prompt: 'Show the most recent unit pass gate transactions in my unit'
  },
  {
    id: 'passes-unit-active-vehicles',
    category: 'GATE PASSES',
    module: 'Pass',
    scope: 'unit',
    icon: 'gates',
    title: 'Active Pass Vehicles',
    description: 'Approved contractor vehicles for my unit',
    prompt: 'Show active contractor pass vehicles assigned to my unit'
  },

  // ADMIN (Unit-Safe — 5 prompts)
  {
    id: 'admin-unit-profile',
    category: 'UNITS',
    module: 'Admin',
    scope: 'unit',
    icon: 'units',
    title: 'My Unit Summary',
    description: 'View status & details for my assigned unit',
    prompt: 'Show the profile and status of my assigned operational unit'
  },
  {
    id: 'admin-unit-employees',
    category: 'UNITS',
    module: 'Admin',
    scope: 'unit',
    icon: 'units',
    title: 'Active Staff Count',
    description: 'Count active employees in my unit',
    prompt: 'How many active employees are currently configured in my unit?'
  },
  {
    id: 'admin-unit-roles',
    category: 'UNITS',
    module: 'Admin',
    scope: 'unit',
    icon: 'units',
    title: 'Role Breakdown',
    description: 'Active unit staff grouped by role',
    prompt: 'Show active employee counts grouped by role in my unit'
  },
  {
    id: 'admin-unit-departments',
    category: 'UNITS',
    module: 'Admin',
    scope: 'unit',
    icon: 'units',
    title: 'Unit Departments',
    description: 'Active staff grouped by department',
    prompt: 'Show active employee counts grouped by department in my unit'
  },
  {
    id: 'admin-unit-designations',
    category: 'UNITS',
    module: 'Admin',
    scope: 'unit',
    icon: 'units',
    title: 'Staff Designations',
    description: 'Active staff counts by designation',
    prompt: 'Show active employee counts grouped by designation in my unit'
  }
];
