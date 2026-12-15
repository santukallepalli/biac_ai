import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { InspectionparamatersListComponent } from './inspectionparamaters-list.component';

describe('InspectionparamatersListComponent', () => {
  let component: InspectionparamatersListComponent;
  let fixture: ComponentFixture<InspectionparamatersListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ InspectionparamatersListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InspectionparamatersListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
