import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionheadersListComponent } from './inspectionheaders-list.component';

describe('InspectionheadersListComponent', () => {
  let component: InspectionheadersListComponent;
  let fixture: ComponentFixture<InspectionheadersListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionheadersListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionheadersListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
